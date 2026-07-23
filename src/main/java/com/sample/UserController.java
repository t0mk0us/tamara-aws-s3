package com.sample;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // <-- Marks this class as a web REST endpoint handler
@RequestMapping("/api/users") // <-- Sets base URL to http://localhost:8080/api/users
public class UserController {

    private final S3DbManager s3Manager;

    // Spring automatically injects our S3 service here
    public UserController(S3DbManager s3Manager) {
        this.s3Manager = s3Manager;
    }

    // GET: http://localhost:8080/api/users
    @GetMapping
    public List<User> getAllUsers() {
        return s3Manager.readUsers();
    }

    // POST: http://localhost:8080/api/users
    @PostMapping
    public String createUser(@RequestBody User newUser) {
        // Generate an ID if one isn't provided
        User userToSave = new User(
            newUser.id() == 0 ? System.currentTimeMillis() : newUser.id(),
            newUser.name(),
            newUser.email(),
            newUser.role(),
            newUser.isActive()
        );
        s3Manager.addUser(userToSave);
        return "User " + userToSave.name() + " saved to S3 successfully!";
    }

    // DELETE: http://localhost:8080/api/users/12345
    @DeleteMapping("/delete/{id}")
    public String removeUser(@PathVariable long id) {
        s3Manager.deleteUser(id);
        return "User with ID " + id + " deleted from S3 successfully!";
    }
    
    // UPDATE: http://localhost:8080/api/users/update
    @PutMapping("/update")
    public String updateUser(@RequestBody User modifiedUser) {
        s3Manager.updateUser(modifiedUser);
        return "User with ID " + modifiedUser.id() + " modified S3 successfully!";
    }
}
