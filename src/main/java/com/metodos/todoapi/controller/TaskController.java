package com.metodos.todoapi.controller;

import com.metodos.todoapi.dto.TaskRequest;
import com.metodos.todoapi.dto.TaskResponse;
import com.metodos.todoapi.model.TaskStatus;
import com.metodos.todoapi.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tareas", description = "Endpoints para la gestión del ciclo de vida de tareas por hacer (To-Do List)")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Crear una nueva tarea", description = "Registra una tarea con título obligatorio, descripción y fecha límite opcionales.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Tarea creada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
    })
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar todas las tareas", description = "Retorna el listado completo de tareas registradas. Permite filtrar por estado de manera opcional.")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @Parameter(description = "Filtrar por estado de la tarea (PENDING, IN_PROGRESS, COMPLETED)")
            @RequestParam(required = false) TaskStatus status) {
        
        List<TaskResponse> response = (status != null) 
                ? taskService.getTasksByStatus(status) 
                : taskService.getAllTasks();
                
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una tarea por ID", description = "Retorna los detalles de una tarea específica mediante su identificador numérico.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea encontrada"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<TaskResponse> getTaskById(
            @Parameter(description = "ID de la tarea", required = true)
            @PathVariable Long id) {
        
        TaskResponse response = taskService.getTaskById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una tarea existente", description = "Modifica todos o parte de los campos de una tarea identificada por su ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Tarea actualizada exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<TaskResponse> updateTask(
            @Parameter(description = "ID de la tarea a actualizar", required = true)
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {
        
        TaskResponse response = taskService.updateTask(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea", description = "Elimina físicamente una tarea del sistema usando su ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Tarea eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<Void> deleteTask(
            @Parameter(description = "ID de la tarea a eliminar", required = true)
            @PathVariable Long id) {
        
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
