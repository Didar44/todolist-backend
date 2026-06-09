package com.example.todolist;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public List<TaskResponseDto> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public TaskResponseDto createTask(TaskRequestDto requestDto) {
        TaskEntity task = new TaskEntity();

        task.setTitle(requestDto.getTitle());
        task.setCompleted(false);
        task.setCompletedDate(null);

        TaskEntity savedTask = taskRepository.save(task);

        return convertToDto(savedTask);
    }

    public TaskResponseDto updateTask(Long id, TaskRequestDto requestDto) {
        TaskEntity task = getTaskById(id);

        task.setTitle(requestDto.getTitle());

        TaskEntity updatedTask = taskRepository.save(task);

        return convertToDto(updatedTask);
    }

    public TaskResponseDto completeTask(Long id) {
        TaskEntity task = getTaskById(id);

        task.setCompleted(true);
        task.setCompletedDate(LocalDate.now());

        TaskEntity savedTask = taskRepository.save(task);

        return convertToDto(savedTask);
    }

    public TaskResponseDto returnTaskBack(Long id) {
        TaskEntity task = getTaskById(id);

        task.setCompleted(false);
        task.setCompletedDate(null);

        TaskEntity savedTask = taskRepository.save(task);

        return convertToDto(savedTask);
    }

    public void deleteTask(Long id) {
        TaskEntity task = getTaskById(id);
        taskRepository.delete(task);
    }

    private TaskEntity getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));
    }

    private TaskResponseDto convertToDto(TaskEntity task) {
        TaskResponseDto dto = new TaskResponseDto();

        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setCompleted(task.isCompleted());
        dto.setCompletedDate(task.getCompletedDate());

        return dto;
    }
}