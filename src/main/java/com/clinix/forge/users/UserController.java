package com.clinix.forge.users;

import com.clinix.forge.core.payload.ClinixApiResponse;
import com.clinix.forge.core.payload.PaginationMetadata;
import com.clinix.forge.users.dto.CreateUserRequest;
import com.clinix.forge.users.dto.UpdateUserRequest;
import com.clinix.forge.users.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for managing system users")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new user", description = "Creates a new system user.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Username already exists")
    })
    public ResponseEntity<ClinixApiResponse<UserResponse>> createUser(
            @RequestBody @Valid CreateUserRequest request
    ) {
        UserResponse response = userService.createUser(request);
        return ClinixApiResponse.success(HttpStatus.CREATED, response, "User added");
    }

    @GetMapping
    @Operation(summary = "Get users (Paginated)", description = "Retrieves a paginated list of all users.")
    public ResponseEntity<ClinixApiResponse<List<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page number must be greater than or equal to 0.") int pageNo,
            @RequestParam(defaultValue = "10") @Min(value = 5, message = "Page size must be at least 5.") @Max(value = 1000, message = "Page size must be less than or equal to 1000.") int pageSize
    ) {
        Page<UserResponse> users = userService.getAllUsers(pageNo, pageSize);
        return ClinixApiResponse.paginated(
                HttpStatus.OK,
                users.getContent(),
                PaginationMetadata.of(users),
                "Users fetched"
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a single user's details by database ID.")
    public ResponseEntity<ClinixApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ClinixApiResponse.success(HttpStatus.OK, user, "User details fetched");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user by ID", description = "Updates an existing user's details.")
    public ResponseEntity<ClinixApiResponse<UserResponse>> updateUserById(
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserRequest request
    ) {
        UserResponse updatedUser = userService.updateUserById(id, request);
        return ClinixApiResponse.success(HttpStatus.OK, updatedUser, "User updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user by ID", description = "Deletes a user record based on ID.")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
