
package com.klef.soa.sdp.test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
public class UserServiceIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DiscoveryClient discoveryClient;

    // Replace these with your ADMIN login credentials
    private String email = "admin@gmail.com";
    private String password = "admin";

    // =====================================================
    // GET JWT TOKEN
    // =====================================================

    public String getJWTToken() throws Exception
    {
        String loginRequest =
                "{\"email\":\"" + email +
                "\",\"password\":\"" + password + "\"}";

        String response = mockMvc.perform(
                post("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);

        return jsonNode.get("token").asText();
    }

    // =====================================================
    // GET USER ID FROM LOGIN RESPONSE
    // =====================================================

    public Long getUserId() throws Exception
    {
        String loginRequest =
                "{\"email\":\"" + email +
                "\",\"password\":\"" + password + "\"}";

        String response = mockMvc.perform(
                post("/user/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(response);

        return jsonNode.get("id").asLong();
    }

    // =====================================================
    // TC1: VALID JWT TOKEN
    // =====================================================

    @Test
    public void testValidWorkflow() throws Exception
    {
        String token = getJWTToken();

        mockMvc.perform(
                get("/user/displayall")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // =====================================================
    // TC2: INVALID JWT TOKEN
    // =====================================================

    @Test
    public void testInvalidJWT() throws Exception
    {
        mockMvc.perform(
                get("/user/displayall")
                .header("Authorization", "Bearer InvalidToken"))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================
    // TC3: NO JWT TOKEN
    // =====================================================

    @Test
    public void testNoJWTToken() throws Exception
    {
        mockMvc.perform(
                get("/user/displayall"))
                .andExpect(status().isUnauthorized());
    }

    // =====================================================
    // TC4: LOAD BALANCING
    // =====================================================

    @Test
    public void testLoadBalancing() throws Exception
    {
        String token = getJWTToken();

        Long userId = getUserId();

        int instances =
                discoveryClient.getInstances("ComplaintService").size();

        assertTrue(instances >= 2);

        for(int i = 0; i < 10; i++)
        {
            mockMvc.perform(
                    get("/user/" + userId + "/complaints")
                    .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }
    }

    // =====================================================
    // TC5: SERVICE DISCOVERY FAILURE
    // =====================================================

    @Test
    public void testServiceDiscoveryFailure() throws Exception
    {
        String token = getJWTToken();

        Long userId = getUserId();

        int instances =
                discoveryClient.getInstances("ComplaintService").size();

        assertTrue(instances >= 1);

        mockMvc.perform(
                get("/user/" + userId + "/complaints")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    // =====================================================
    // TC6: PUBLIC TEST API
    // =====================================================

    @Test
    public void testPublicTestAPI() throws Exception
    {
        mockMvc.perform(
                get("/user/test"))
                .andExpect(status().isOk())
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().string("Test API call"));
    }
}
