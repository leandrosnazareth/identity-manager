package com.leandrosnazareth.identity_manager.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leandrosnazareth.identity_manager.repository.RoleRepository;

@SpringBootTest
@AutoConfigureMockMvc
class UserFlowIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private RoleRepository roleRepository;

	private String bearerToken;

	@BeforeEach
	void setup() throws Exception {
		if (bearerToken == null) {
			bearerToken = obtainToken();
		}
	}

	@Test
	void shouldCreateAndListUser() throws Exception {
		Long userRoleId = roleRepository.findByNameIgnoreCase("ROLE_USER")
			.map(role -> role.getId())
			.orElseThrow();

		Map<String, Object> payload = Map.of(
			"username", "jane.doe",
			"email", "jane.doe@local",
			"firstName", "Jane",
			"lastName", "Doe",
			"password", "Password@123",
			"level", 3,
			"enabled", true,
			"locked", false,
			"roleIds", Set.of(userRoleId)
		);

		mockMvc.perform(post("/api/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(payload)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.username").value("jane.doe"));

		MvcResult listResult = mockMvc.perform(get("/api/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken)
				.param("search", "jane")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andReturn();

		JsonNode page = objectMapper.readTree(listResult.getResponse().getContentAsString());
		assertThat(page.get("content").toString()).contains("jane.doe");
	}

	private String obtainToken() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"username":"admin","password":"Admin@123"}
					"""))
			.andExpect(status().isOk())
			.andReturn();

		JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
		String accessToken = jsonNode.get("token").get("accessToken").asText();
		return "Bearer " + accessToken;
	}
}
