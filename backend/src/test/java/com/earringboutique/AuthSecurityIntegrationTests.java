package com.earringboutique;

import com.earringboutique.model.CustomerUser;
import com.earringboutique.repository.CustomerUserRepository;
import com.earringboutique.repository.CustomerAddressRepository;
import com.earringboutique.repository.CustomerOrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.jwt.secret=test-jwt-secret-at-least-32-characters-long"
})
@AutoConfigureMockMvc
class AuthSecurityIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CustomerAddressRepository addressRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearUsers() {
        orderRepository.deleteAll();
        addressRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registersHashesVerifiesAndLogsInCustomer() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test Customer\",\"email\":\"customer@example.com\",\"password\":\"secure123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").exists());

        CustomerUser user = userRepository.findByEmail("customer@example.com").orElseThrow();
        assertFalse(user.getPasswordHash().equals("secure123"));
        assertTrue(passwordEncoder.matches("secure123", user.getPasswordHash()));

        mockMvc.perform(post("/api/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("token", user.getVerificationToken()))))
                .andExpect(status().isOk());

        String loginJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"customer@example.com\",\"password\":\"secure123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode login = objectMapper.readTree(loginJson);
        String token = login.path("accessToken").asText();

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("customer@example.com"));
    }

    @Test
    void rejectsUnauthenticatedOrderAndAdminProductMutation() throws Exception {
        mockMvc.perform(get("/api/orders/LS-NOT-FOUND"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Forbidden Product\",\"price\":100,\"discountPrice\":80,\"quantity\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsForgotPasswordEnumerationWithGenericResponse() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"missing@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void persistsAddressAndOrderHistoryForAuthenticatedCustomer() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Address Customer\",\"email\":\"address@example.com\",\"password\":\"secure123\"}"))
                .andExpect(status().isCreated());

        CustomerUser user = userRepository.findByEmail("address@example.com").orElseThrow();
        mockMvc.perform(post("/api/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + user.getVerificationToken() + "\"}"))
                .andExpect(status().isOk());

        String loginJson = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"address@example.com\",\"password\":\"secure123\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode login = objectMapper.readTree(loginJson);
        String token = login.path("accessToken").asText();

        mockMvc.perform(post("/api/me/addresses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Address Customer\",\"phone\":\"9876543210\",\"addressLineOne\":\"12 Rose Street\",\"city\":\"Chennai\",\"state\":\"Tamil Nadu\",\"pincode\":\"600001\",\"isDefault\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.addressLineOne").value("12 Rose Street"));

        mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"COD\",\"fullName\":\"Address Customer\",\"email\":\"address@example.com\",\"phone\":\"9876543210\",\"address\":\"12 Rose Street\",\"city\":\"Chennai\",\"state\":\"Tamil Nadu\",\"pincode\":\"600001\",\"items\":[{\"productId\":1,\"quantity\":1}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(get("/api/orders/my")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].items").exists())
                .andExpect(jsonPath("$[0].deliveryAddress").exists());
    }
}
