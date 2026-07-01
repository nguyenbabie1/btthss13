package com.example.karaokepos.integration;

import com.example.karaokepos.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KaraokeApiIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired CustomerRepository customerRepository;
    @Autowired BranchRepository branchRepository;
    @Autowired RoomRepository roomRepository;
    @Autowired ServiceItemRepository serviceItemRepository;

    @Test
    void fullFlowFromLoginToPayment() throws Exception {
        String cashierToken = login("cashier@demo.com", "123456");
        String customerToken = login("customer@demo.com", "123456");
        Long customerId = customerRepository.findAll().get(0).getId();
        Long branchId = branchRepository.findAll().get(0).getId();
        Long roomId = roomRepository.findByBranchId(branchId).get(0).getId();
        Long serviceItemId = serviceItemRepository.findByBranchId(branchId).get(0).getId();
        LocalDateTime start = LocalDateTime.now().plusDays(2);

        String bookingBody = objectMapper.writeValueAsString(Map.of(
                "customerId", customerId,
                "branchId", branchId,
                "roomIds", new Long[]{roomId},
                "startTime", start.toString(),
                "endTime", start.plusHours(2).toString()
        ));
        String bookingJson = mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        Long bookingId = objectMapper.readTree(bookingJson).get("id").asLong();

        mockMvc.perform(post("/api/bookings/{id}/confirm", bookingId)
                        .header("Authorization", "Bearer " + cashierToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        String sessionJson = mockMvc.perform(post("/api/room-sessions/check-in")
                        .header("Authorization", "Bearer " + cashierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("bookingId", bookingId, "roomId", roomId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andReturn().getResponse().getContentAsString();
        Long sessionId = objectMapper.readTree(sessionJson).get("id").asLong();

        mockMvc.perform(post("/api/service-orders")
                        .header("Authorization", "Bearer " + cashierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "roomSessionId", sessionId,
                                "items", new Object[]{Map.of("serviceItemId", serviceItemId, "quantity", 2)}
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").exists());

        mockMvc.perform(post("/api/room-sessions/{id}/check-out", sessionId)
                        .header("Authorization", "Bearer " + cashierToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        String invoiceJson = mockMvc.perform(post("/api/invoices")
                        .header("Authorization", "Bearer " + cashierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("roomSessionId", sessionId, "surchargeAmount", 0, "discountAmount", 0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNPAID"))
                .andReturn().getResponse().getContentAsString();
        JsonNode invoice = objectMapper.readTree(invoiceJson);

        mockMvc.perform(post("/api/payments")
                        .header("Authorization", "Bearer " + cashierToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("invoiceId", invoice.get("id").asLong(), "amount", invoice.get("totalAmount").decimalValue(), "paymentMethod", "CASH"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    private String login(String username, String password) throws Exception {
        String json = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("accessToken").asText();
    }
}
