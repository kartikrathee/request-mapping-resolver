package com.example.requestmapping.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive test suite for AdvancedMappingController.
 * Tests all advanced @RequestMapping techniques including:
 * - Path Variables
 * - Request Parameters
 * - Request Headers
 * - Combined mapping techniques
 * - Error scenarios
 */
@WebMvcTest(AdvancedMappingController.class)
@DisplayName("Advanced Request Mapping Controller Tests")
class AdvancedMappingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Setup is handled by Spring Boot test context
    }

    @Nested
    @DisplayName("Path Variable Mapping Tests")
    class PathVariableMappingTests {

        @Test
        @DisplayName("Should return user when valid ID is provided")
        void shouldReturnUserWhenValidIdProvided() throws Exception {
            // Given
            Long userId = 1L;

            // When & Then
            mockMvc.perform(get("/api/users/{id}", userId))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("User found successfully")))
                    .andExpect(jsonPath("$.requestType", is("Path Variable Mapping")))
                    .andExpect(jsonPath("$.data.id", is(1)))
                    .andExpect(jsonPath("$.data.name", is("John Doe")))
                    .andExpect(jsonPath("$.data.email", is("john.doe@example.com")))
                    .andExpect(jsonPath("$.data.role", is("USER")));
        }

        @Test
        @DisplayName("Should return 404 when user ID does not exist")
        void shouldReturn404WhenUserIdDoesNotExist() throws Exception {
            // Given
            Long nonExistentUserId = 999L;

            // When & Then
            mockMvc.perform(get("/api/users/{id}", nonExistentUserId))
                    .andDo(print())
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(false)))
                    .andExpect(jsonPath("$.message", is("User not found with ID: " + nonExistentUserId)))
                    .andExpect(jsonPath("$.requestType", is("Path Variable Mapping")));
        }

        @Test
        @DisplayName("Should handle different user IDs correctly")
        void shouldHandleDifferentUserIdsCorrectly() throws Exception {
            // Test user ID 2
            mockMvc.perform(get("/api/users/{id}", 2L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id", is(2)))
                    .andExpect(jsonPath("$.data.name", is("Jane Smith")))
                    .andExpect(jsonPath("$.data.role", is("ADMIN")));

            // Test user ID 3
            mockMvc.perform(get("/api/users/{id}", 3L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id", is(3)))
                    .andExpect(jsonPath("$.data.name", is("Bob Johnson")))
                    .andExpect(jsonPath("$.data.role", is("USER")));
        }
    }

    @Nested
    @DisplayName("Request Parameter Mapping Tests")
    class RequestParameterMappingTests {

        @Test
        @DisplayName("Should return all orders with default sorting")
        void shouldReturnAllOrdersWithDefaultSorting() throws Exception {
            mockMvc.perform(get("/api/orders"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Orders retrieved successfully")))
                    .andExpect(jsonPath("$.requestType", is("Request Parameter Mapping")))
                    .andExpect(jsonPath("$.sortOrder", is("asc")))
                    .andExpect(jsonPath("$.statusFilter", is(nullValue())))
                    .andExpect(jsonPath("$.data", hasSize(5)))
                    .andExpect(jsonPath("$.totalCount", is(5)));
        }

        @Test
        @DisplayName("Should return orders sorted in descending order")
        void shouldReturnOrdersSortedInDescendingOrder() throws Exception {
            mockMvc.perform(get("/api/orders")
                    .param("sort", "desc"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sortOrder", is("desc")))
                    .andExpect(jsonPath("$.data", hasSize(5)));
        }

        @Test
        @DisplayName("Should filter orders by status")
        void shouldFilterOrdersByStatus() throws Exception {
            mockMvc.perform(get("/api/orders")
                    .param("status", "completed"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusFilter", is("completed")))
                    .andExpect(jsonPath("$.data", hasSize(3)))
                    .andExpect(jsonPath("$.totalCount", is(3)));
        }

        @Test
        @DisplayName("Should combine sorting and filtering")
        void shouldCombineSortingAndFiltering() throws Exception {
            mockMvc.perform(get("/api/orders")
                    .param("sort", "desc")
                    .param("status", "completed"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sortOrder", is("desc")))
                    .andExpect(jsonPath("$.statusFilter", is("completed")))
                    .andExpect(jsonPath("$.data", hasSize(3)))
                    .andExpect(jsonPath("$.totalCount", is(3)));
        }

        @Test
        @DisplayName("Should handle empty status filter")
        void shouldHandleEmptyStatusFilter() throws Exception {
            mockMvc.perform(get("/api/orders")
                    .param("status", ""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.statusFilter", is("")))
                    .andExpect(jsonPath("$.data", hasSize(5)));
        }
    }

    @Nested
    @DisplayName("Request Header Mapping Tests")
    class RequestHeaderMappingTests {

        @Test
        @DisplayName("Should return status with supported client version")
        void shouldReturnStatusWithSupportedClientVersion() throws Exception {
            mockMvc.perform(get("/api/status")
                    .header("X-Client-Version", "1.2"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Status endpoint accessed with client version")))
                    .andExpect(jsonPath("$.requestType", is("Request Header Mapping")))
                    .andExpect(jsonPath("$.clientVersion", is("1.2")))
                    .andExpect(jsonPath("$.versionSupported", is(true)))
                    .andExpect(jsonPath("$.apiLevel", is("v2")))
                    .andExpect(jsonPath("$.features", hasSize(3)))
                    .andExpect(jsonPath("$.features", containsInAnyOrder("advanced-search", "real-time-updates", "analytics")));
        }

        @Test
        @DisplayName("Should return status with unsupported client version")
        void shouldReturnStatusWithUnsupportedClientVersion() throws Exception {
            mockMvc.perform(get("/api/status")
                    .header("X-Client-Version", "0.9"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.clientVersion", is("0.9")))
                    .andExpect(jsonPath("$.versionSupported", is(false)))
                    .andExpect(jsonPath("$.apiLevel", is("v1")))
                    .andExpect(jsonPath("$.features", hasSize(1)))
                    .andExpect(jsonPath("$.features[0]", is("basic-search")))
                    .andExpect(jsonPath("$.upgradeRecommended", is(true)));
        }

        @Test
        @DisplayName("Should return 404 when client version header is missing")
        void shouldReturn404WhenClientVersionHeaderIsMissing() throws Exception {
            mockMvc.perform(get("/api/status"))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should handle invalid version format")
        void shouldHandleInvalidVersionFormat() throws Exception {
            mockMvc.perform(get("/api/status")
                    .header("X-Client-Version", "invalid"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.versionSupported", is(false)));
        }
    }

    @Nested
    @DisplayName("Combined Mapping Techniques Tests")
    class CombinedMappingTechniquesTests {

        @Test
        @DisplayName("Should handle combined path variable, request param, and header")
        void shouldHandleCombinedMappingTechniques() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/orders", 1L)
                    .param("sort", "desc")
                    .param("limit", "3")
                    .header("X-Client-Version", "1.2"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("User orders retrieved successfully")))
                    .andExpect(jsonPath("$.requestType", is("Combined Mapping (Path Variable + Request Param + Header)")))
                    .andExpect(jsonPath("$.user.id", is(1)))
                    .andExpect(jsonPath("$.user.name", is("John Doe")))
                    .andExpect(jsonPath("$.sortOrder", is("desc")))
                    .andExpect(jsonPath("$.limit", is(3)))
                    .andExpect(jsonPath("$.clientVersion", is("1.2")))
                    .andExpect(jsonPath("$.orders", hasSize(3)))
                    .andExpect(jsonPath("$.totalOrders", is(3)));
        }

        @Test
        @DisplayName("Should return 404 for non-existent user in combined mapping")
        void shouldReturn404ForNonExistentUserInCombinedMapping() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/orders", 999L)
                    .header("X-Client-Version", "1.0"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success", is(false)))
                    .andExpect(jsonPath("$.message", is("User not found with ID: 999")));
        }

        @Test
        @DisplayName("Should use default values in combined mapping")
        void shouldUseDefaultValuesInCombinedMapping() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/orders", 2L)
                    .header("X-Client-Version", "1.0"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sortOrder", is("asc")))
                    .andExpect(jsonPath("$.limit", is(10)));
        }

        @Test
        @DisplayName("Should require header for combined mapping")
        void shouldRequireHeaderForCombinedMapping() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/orders", 1L))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Conditional Header Mapping Tests")
    class ConditionalHeaderMappingTests {

        @Test
        @DisplayName("Should access admin status with correct token")
        void shouldAccessAdminStatusWithCorrectToken() throws Exception {
            mockMvc.perform(get("/api/admin/status")
                    .header("X-Admin-Token", "admin123"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Admin status accessed successfully")))
                    .andExpect(jsonPath("$.requestType", is("Conditional Header Mapping")))
                    .andExpect(jsonPath("$.adminToken", is("admin123")))
                    .andExpect(jsonPath("$.serverStatus", is("healthy")))
                    .andExpect(jsonPath("$.accessLevel", is("ADMIN")))
                    .andExpect(jsonPath("$.activeUsers", is(3)))
                    .andExpect(jsonPath("$.totalOrders", is(5)));
        }

        @Test
        @DisplayName("Should return 404 with incorrect admin token")
        void shouldReturn404WithIncorrectAdminToken() throws Exception {
            mockMvc.perform(get("/api/admin/status")
                    .header("X-Admin-Token", "wrongtoken"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 404 without admin token header")
        void shouldReturn404WithoutAdminTokenHeader() throws Exception {
            mockMvc.perform(get("/api/admin/status"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Multiple Path Variables Tests")
    class MultiplePathVariablesTests {

        @Test
        @DisplayName("Should return user settings profile section")
        void shouldReturnUserSettingsProfileSection() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/profile/{section}", 1L, "settings"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Profile section retrieved successfully")))
                    .andExpect(jsonPath("$.requestType", is("Multiple Path Variables")))
                    .andExpect(jsonPath("$.user.id", is(1)))
                    .andExpect(jsonPath("$.section", is("settings")))
                    .andExpect(jsonPath("$.profileData.theme", is("dark")))
                    .andExpect(jsonPath("$.profileData.notifications", is(true)))
                    .andExpect(jsonPath("$.profileData.language", is("en")));
        }

        @Test
        @DisplayName("Should return user preferences profile section")
        void shouldReturnUserPreferencesProfileSection() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/profile/{section}", 2L, "preferences"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.user.id", is(2)))
                    .andExpect(jsonPath("$.section", is("preferences")))
                    .andExpect(jsonPath("$.profileData.timezone", is("UTC")))
                    .andExpect(jsonPath("$.profileData.dateFormat", is("yyyy-MM-dd")))
                    .andExpect(jsonPath("$.profileData.currency", is("USD")));
        }

        @Test
        @DisplayName("Should handle invalid profile section")
        void shouldHandleInvalidProfileSection() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/profile/{section}", 1L, "invalid"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.section", is("invalid")))
                    .andExpect(jsonPath("$.profileData.message", is("Section not found: invalid")));
        }

        @Test
        @DisplayName("Should return 404 for non-existent user in profile section")
        void shouldReturn404ForNonExistentUserInProfileSection() throws Exception {
            mockMvc.perform(get("/api/users/{userId}/profile/{section}", 999L, "settings"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.success", is(false)))
                    .andExpect(jsonPath("$.message", is("User not found with ID: 999")));
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle invalid path variable type")
        void shouldHandleInvalidPathVariableType() throws Exception {
            mockMvc.perform(get("/api/users/invalid"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should handle missing required headers gracefully")
        void shouldHandleMissingRequiredHeadersGracefully() throws Exception {
            // Test endpoints that require headers
            mockMvc.perform(get("/api/status"))
                    .andExpect(status().isNotFound());

            mockMvc.perform(get("/api/users/1/orders"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("Response Format Tests")
    class ResponseFormatTests {

        @Test
        @DisplayName("Should return properly formatted JSON responses")
        void shouldReturnProperlyFormattedJsonResponses() throws Exception {
            mockMvc.perform(get("/api/users/1"))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasKey("success")))
                    .andExpect(jsonPath("$", hasKey("message")))
                    .andExpect(jsonPath("$", hasKey("requestType")))
                    .andExpect(jsonPath("$", hasKey("data")));
        }

        @Test
        @DisplayName("Should include server time in status responses")
        void shouldIncludeServerTimeInStatusResponses() throws Exception {
            mockMvc.perform(get("/api/status")
                    .header("X-Client-Version", "1.0"))
                    .andExpect(jsonPath("$", hasKey("serverTime")));
        }
    }
}
