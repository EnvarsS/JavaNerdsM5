package org.codegym.springbootdemo.web;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.codegym.springbootdemo.model.dto.PatchUserDto;
import org.codegym.springbootdemo.model.dto.UserDto;
import org.codegym.springbootdemo.model.entity.User;
import org.codegym.springbootdemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
    }

    @Test
    void createUserShouldPersistAndCreate201() throws Exception {
        String email = "test@gmail.com";
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createUserDto(email))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("John"));

        assertThat(userRepository.findByEmail(email)).isPresent();

    }

    @Test
    void createUserShouldReturn400WhenDuplicateEmail() throws Exception {
        UserDto userDto = createUserDto("test@gmail.com");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createUserShouldReturn400WhenValidationFails() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setFirstName("J");
        userDto.setLastName("S");
        userDto.setEmail("");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFindAndReturnAllUsers() throws Exception {
        userRepository.save(createUser());

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.[0].firstName").value("John"))
                .andExpect(jsonPath("$.[0].lastName").value("Doe"));
    }

    @Test
    void shouldFindAndReturnUserById() throws Exception {
        User savedUser = userRepository.save(createUser());

        mockMvc.perform(get("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(savedUser.getFirstName()))
                .andExpect(jsonPath("$.lastName").value(savedUser.getLastName()))
                .andExpect(jsonPath("$.email").value(savedUser.getEmail()))
                .andExpect(jsonPath("$.age").value(savedUser.getAge()));
    }

    @Test
    void shouldReturn404WhenUserNotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUserShouldRemoveUserAndReturn204() throws Exception {
        User savedUser = userRepository.save(createUser());

        mockMvc.perform(delete("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isOk());

        assertThat(userRepository.findByEmail(savedUser.getEmail())).isEmpty();
    }

    @Test
    void deleteUserShouldReturn404WhenUserNotFound() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", 999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUserShouldUpdateAndReturnUser() throws Exception {
        User savedUser = userRepository.save(createUser());
        UserDto userDto = createUserDto("newmail@gmail.com");

        mockMvc.perform(put("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(userDto.getEmail()))
                .andExpect(jsonPath("$.firstName").value(userDto.getFirstName()))
                .andExpect(jsonPath("$.lastName").value(userDto.getLastName()))
                .andExpect(jsonPath("$.age").value(savedUser.getAge()));
    }

    @Test
    void updateUserShouldReturn404WhenUserNotFound() throws Exception {
        UserDto userDto = createUserDto("mail@gmail.com");
        mockMvc.perform(put("/api/users/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateUserShouldReturn400WhenDuplicateEmail() throws Exception {
        User savedUser = userRepository.save(createUser());
        UserDto updatedUser = createUserDto("mail@gmail.com");

        mockMvc.perform(put("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedUser)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchUserShouldUpdateAndReturnUser() throws Exception {
        User savedUser = userRepository.save(createUser());
        PatchUserDto patchUserDto = new PatchUserDto();
        patchUserDto.setFirstName("Jane");
        patchUserDto.setAge(20);

        mockMvc.perform(patch("/api/users/{id}", savedUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchUserDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(patchUserDto.getFirstName()))
                .andExpect(jsonPath("$.age").value(patchUserDto.getAge()))
                .andExpect(jsonPath("$.lastName").value(savedUser.getLastName()))
                .andExpect(jsonPath("$.email").value(savedUser.getEmail()));
    }

    private UserDto createUserDto(String email) {
        UserDto userDto = new UserDto();
        userDto.setFirstName("John");
        userDto.setLastName("Doe");
        userDto.setEmail(email);
        return userDto;
    }

    private User createUser() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail("mail@gmail.com");
        user.setAge(18);
        return user;
    }

}
