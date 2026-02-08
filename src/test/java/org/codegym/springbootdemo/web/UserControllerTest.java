package org.codegym.springbootdemo.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.codegym.springbootdemo.exception.UserNotFoundException;
import org.codegym.springbootdemo.model.dto.GeneralUserInfoDto;
import org.codegym.springbootdemo.model.dto.PatchUserDto;
import org.codegym.springbootdemo.model.dto.UserDto;
import org.codegym.springbootdemo.model.dto.UserInfoDto;
import org.codegym.springbootdemo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createUserShouldReturn201WhenValidRequest() throws Exception {
        UserDto userDto = createUserDto("john@gmail.com");
        when(userService.create(any(UserDto.class))).thenReturn(userDto);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@gmail.com"))
                .andExpect(jsonPath("$.firstName").value("John"));
        verify(userService).create(any(UserDto.class));
    }

    @Test
    void createUserShouldReturn400whenValidationFails() throws Exception {
        UserDto userDto = createUserDto("invalid-email");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUserShouldReturn200WhenValidRequest() throws Exception {
        UserDto userDto = createUserDto("john@gmail.com");
        when(userService.update(any(UserDto.class), any(Long.class))).thenReturn(userDto);

        mockMvc.perform(put("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(userDto.getEmail()))
                .andExpect(jsonPath("$.firstName").value(userDto.getFirstName()));
        verify(userService).update(any(UserDto.class), any(Long.class));
    }

    @Test
    void updateUserShouldReturn400whenValidationFails() throws Exception {
        UserDto userDto = createUserDto("invalid-email");

        mockMvc.perform(put("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchUserShouldReturn200WhenValidPatch() throws Exception{
        PatchUserDto patchUserDto = new PatchUserDto();
        patchUserDto.setEmail("mail@gmail.com");

        when(userService.patch(any(PatchUserDto.class), any(Long.class))).thenReturn(patchUserDto);

        mockMvc.perform(patch("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchUserDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(patchUserDto.getEmail()));
        verify(userService).patch(any(PatchUserDto.class), any(Long.class));
    }

    @Test
    void patchUserShouldReturn400WhenInvalidPatch() throws Exception{
        PatchUserDto patchUserDto = new PatchUserDto();
        patchUserDto.setEmail("invalid-email");

        mockMvc.perform(patch("/api/users/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchUserDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteUserShouldReturn204WhenUserExists() throws Exception {
        doNothing().when(userService).delete(any(Long.class));

        mockMvc.perform(delete("/api/users/{id}", 1))
                .andExpect(status().isOk());

        verify(userService).delete(any(Long.class));
    }

    @Test
    void findAllShouldReturn200AndListOfUsers() throws Exception {
        List<GeneralUserInfoDto> users = List.of(
                new GeneralUserInfoDto("John1", "Doe1"),
                new GeneralUserInfoDto("John2", "Doe2")
        );
        when(userService.getUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(users.size()))
                .andExpect(jsonPath("$[0].firstName").value(users.get(0).getFirstName()))
                .andExpect(jsonPath("$[0].lastName").value(users.get(0).getLastName()))
                .andExpect(jsonPath("$[1].firstName").value(users.get(1).getFirstName()))
                .andExpect(jsonPath("$[1].lastName").value(users.get(1).getLastName()));
        verify(userService).getUsers();
    }

    @Test
    void getByIdShouldReturn200AndUserInfo() throws Exception {
        UserInfoDto userDto = new UserInfoDto();
        userDto.setFirstName("John");
        userDto.setLastName("Doe");
        userDto.setEmail("mail@gmail.com");
        userDto.setAge(20);
        when(userService.getUser(any(Long.class))).thenReturn(userDto);

        mockMvc.perform(get("/api/users/{id}", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(userDto.getEmail()))
                .andExpect(jsonPath("$.firstName").value(userDto.getFirstName()))
                .andExpect(jsonPath("$.lastName").value(userDto.getLastName()))
                .andExpect(jsonPath("$.age").value(userDto.getAge()));
        verify(userService).getUser(any(Long.class));
    }

    @Test
    void getByIdShouldReturn404WhenUserNotFound() throws Exception {
        when(userService.getUser(any(Long.class))).thenThrow(new UserNotFoundException("User not found"));

        mockMvc.perform(get("/api/users/{id}", 999L))
                .andExpect(status().isNotFound());
        verify(userService).getUser(any(Long.class));
    }

    private UserDto createUserDto(String email) {
        UserDto userDto = new UserDto();
        userDto.setFirstName("John");
        userDto.setLastName("Doe");
        userDto.setEmail(email);
        return userDto;
    }
}
