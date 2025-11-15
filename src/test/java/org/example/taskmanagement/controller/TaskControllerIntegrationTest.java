package org.example.taskmanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.taskmanagement.dto.TaskDto;
import org.example.taskmanagement.entity.Category;
import org.example.taskmanagement.entity.Task;
import org.example.taskmanagement.entity.User;
import org.example.taskmanagement.repository.CategoryRepository;
import org.example.taskmanagement.repository.TaskRepository;
import org.example.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();

        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password123");
        testUser = userRepository.save(testUser);

        testCategory = new Category();
        testCategory.setName("Work");
        testCategory.setDescription("Work tasks");
        testCategory.setColor("#FF5733");
        testCategory = categoryRepository.save(testCategory);
    }

    @Test
    void createTask_WithValidData_ShouldReturnCreated() throws Exception {
        // Arrange
        TaskDto taskDto = new TaskDto();
        taskDto.setTitle("New Task");
        taskDto.setDescription("Task description");
        taskDto.setStatus(Task.TaskStatus.TODO);
        taskDto.setPriority(Task.TaskPriority.HIGH);
        taskDto.setUserId(testUser.getId());
        taskDto.setCategoryId(testCategory.getId());

        // Act & Assert
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Task"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void createTask_WithMissingTitle_ShouldReturnBadRequest() throws Exception {
        // Arrange
        TaskDto taskDto = new TaskDto();
        taskDto.setDescription("Task description");
        taskDto.setStatus(Task.TaskStatus.TODO);
        taskDto.setUserId(testUser.getId());

        // Act & Assert
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void getAllTasks_ShouldReturnAllTasks() throws Exception {
        // Arrange
        Task task1 = new Task();
        task1.setTitle("Task 1");
        task1.setStatus(Task.TaskStatus.TODO);
        task1.setUser(testUser);
        taskRepository.save(task1);

        Task task2 = new Task();
        task2.setTitle("Task 2");
        task2.setStatus(Task.TaskStatus.IN_PROGRESS);
        task2.setUser(testUser);
        taskRepository.save(task2);

        // Act & Assert
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getTaskById_WhenExists_ShouldReturnTask() throws Exception {
        // Arrange
        Task task = new Task();
        task.setTitle("Test Task");
        task.setDescription("Description");
        task.setStatus(Task.TaskStatus.TODO);
        task.setUser(testUser);
        task.setCategory(testCategory);
        Task savedTask = taskRepository.save(task);

        // Act & Assert
        mockMvc.perform(get("/api/tasks/" + savedTask.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.userId").value(testUser.getId()));
    }

    @Test
    void getTasksByUserId_ShouldReturnUserTasks() throws Exception {
        // Arrange
        Task task = new Task();
        task.setTitle("User Task");
        task.setStatus(Task.TaskStatus.TODO);
        task.setUser(testUser);
        taskRepository.save(task);

        // Act & Assert
        mockMvc.perform(get("/api/tasks/user/" + testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("User Task"));
    }

    @Test
    void updateTask_WithValidData_ShouldReturnUpdated() throws Exception {
        // Arrange
        Task task = new Task();
        task.setTitle("Old Title");
        task.setStatus(Task.TaskStatus.TODO);
        task.setUser(testUser);
        Task savedTask = taskRepository.save(task);

        TaskDto updateDto = new TaskDto();
        updateDto.setTitle("Updated Title");
        updateDto.setDescription("Updated description");
        updateDto.setStatus(Task.TaskStatus.DONE);
        updateDto.setPriority(Task.TaskPriority.LOW);
        updateDto.setUserId(testUser.getId());

        // Act & Assert
        mockMvc.perform(put("/api/tasks/" + savedTask.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void deleteTask_WhenExists_ShouldReturnNoContent() throws Exception {
        // Arrange
        Task task = new Task();
        task.setTitle("Task to delete");
        task.setStatus(Task.TaskStatus.TODO);
        task.setUser(testUser);
        Task savedTask = taskRepository.save(task);

        // Act & Assert
        mockMvc.perform(delete("/api/tasks/" + savedTask.getId()))
                .andExpect(status().isNoContent());
    }
}
