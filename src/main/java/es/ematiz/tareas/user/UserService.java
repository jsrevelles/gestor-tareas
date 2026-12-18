package es.ematiz.tareas.user;

import es.ematiz.tareas.common.ApiExceptions.Conflict;
import es.ematiz.tareas.common.ApiExceptions.NotFound;
import es.ematiz.tareas.user.UserDtos.CreateUserRequest;
import es.ematiz.tareas.user.UserDtos.UserResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return repository.findById(id).map(UserResponse::from).orElseThrow(() -> new NotFound("Usuario no encontrado"));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (repository.existsByEmail(email)) {
            throw new Conflict("Ya existe un usuario con ese email");
        }
        return UserResponse.from(repository.save(new User(request.name().trim(), email)));
    }
}
