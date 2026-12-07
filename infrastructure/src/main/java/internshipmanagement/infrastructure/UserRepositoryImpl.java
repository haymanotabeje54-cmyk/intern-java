
package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * In-memory implementation of UserRepository.
 */
public class UserRepositoryImpl implements UserRepository {

    private final Map<Long, User> users = new LinkedHashMap<>();
    private Long nextId = 1L;

    @Override
    public synchronized User save(User user) {

        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }

        Long id = user.getId();

        if (id == null) {

            while (users.containsKey(nextId)) {
                nextId++;
            }

            id = nextId;
            user.setId(id);
            nextId++;
        }

        users.put(id, user);

        return user;
    }

    @Override
    public synchronized Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public synchronized List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public synchronized Optional<User> findByEmail(String email) {

        if (email == null) {
            return Optional.empty();
        }

        return users.values().stream()
                .filter(user -> email.equals(user.getEmail()))
                .findFirst();
    }

    @Override
    public synchronized boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public synchronized boolean updateProfile(
            Long id,
            String name,
            String email
    ) {
        validateUpdate(id, name, email);

        User user = users.get(id);
        if (user == null) {
            return false;
        }
        if (email != null) {
            boolean emailInUse = users.entrySet().stream()
                    .anyMatch(entry -> !id.equals(entry.getKey())
                            && email.equals(entry.getValue().getEmail()));
            if (emailInUse) {
                throw new IllegalArgumentException("email is already in use");
            }
        }
        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            user.setEmail(email);
        }
        return true;
    }

    @Override
    public synchronized boolean updatePasswordHash(
            Long id,
            String expectedPasswordHash,
            String newPasswordHash
    ) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("id must be a valid user ID");
        }
        if (expectedPasswordHash == null || expectedPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "expectedPasswordHash must not be null or blank");
        }
        if (newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "newPasswordHash must not be null or blank");
        }

        User user = users.get(id);
        if (user == null
                || !Objects.equals(user.getPasswordHash(), expectedPasswordHash)) {
            return false;
        }
        user.setPasswordHash(newPasswordHash);
        return true;
    }

    private void validateUpdate(Long id, String name, String email) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("id must be a valid user ID");
        }
        if (name == null && email == null) {
            throw new IllegalArgumentException(
                    "At least one profile field must be provided");
        }
        if (name != null && name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (email != null
                && (email.isBlank()
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) {
            throw new IllegalArgumentException("email must be a valid address");
        }
    }

    @Override
    public synchronized void deleteById(Long id) {
        users.remove(id);
    }
}
