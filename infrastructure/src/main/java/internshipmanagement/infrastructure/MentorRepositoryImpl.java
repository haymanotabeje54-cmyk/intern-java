package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory implementation of {@link MentorRepository}.
 *
 * <p>Data is held only for the lifetime of this repository instance and is not
 * persisted to a database.</p>
 */
public class MentorRepositoryImpl implements MentorRepository {
    private final Map<Long, Mentor> mentors = new LinkedHashMap<>();
    private Long nextId = 1L;

    /**
     * Saves a new mentor or updates an existing mentor.
     *
     * @param mentor the mentor to save
     * @return the saved mentor
     * @throws IllegalArgumentException if mentor is {@code null}
     * @throws IllegalStateException if no mentor identifiers remain
     */
    @Override
    public synchronized Mentor save(Mentor mentor) {
        if (mentor == null) {
            throw new IllegalArgumentException("mentor must not be null");
        }

        Long id = mentor.getId();
        if (id == null) {
            if (nextId == null) {
                throw new IllegalStateException("No mentor identifiers remain");
            }
            while (mentors.containsKey(nextId)) {
                if (nextId == Long.MAX_VALUE) {
                    nextId = null;
                    throw new IllegalStateException("No mentor identifiers remain");
                }
                nextId++;
            }
            id = nextId;
            mentor.setId(id);
            nextId = nextId == Long.MAX_VALUE ? null : nextId + 1;
        }

        mentors.put(id, mentor);
        return mentor;
    }

    /**
     * Finds a mentor by its identifier.
     *
     * @param id the mentor identifier
     * @return an optional containing the mentor if found
     */
    @Override
    public synchronized Optional<Mentor> findById(Long id) {
        return Optional.ofNullable(mentors.get(id));
    }

    /**
     * Retrieves all mentors in insertion order.
     *
     * @return a snapshot list of all mentors
     */
    @Override
    public synchronized List<Mentor> findAll() {
        return new ArrayList<>(mentors.values());
    }

    /**
     * Finds a mentor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return an optional containing the first matching mentor if found
     */
    @Override
    public synchronized Optional<Mentor> findByUserId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return mentors.values().stream()
                .filter(mentor -> userId.equals(mentor.getUserId()))
                .findFirst();
    }

    /**
     * Deletes a mentor by its identifier. Does nothing if no matching mentor
     * exists.
     *
     * @param id the mentor identifier
     */
    @Override
    public synchronized void deleteById(Long id) {
        mentors.remove(id);
    }
}
