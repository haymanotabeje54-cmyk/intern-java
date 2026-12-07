package internshipmanagement.application;

import internshipmanagement.domain.*;

import java.util.List;
import java.util.Optional;

/**
 * Provides mentor-related application operations.
 */
public class MentorService {
    private final MentorRepository mentorRepository;

    /**
     * Creates a mentor service using the supplied repository.
     *
     * @param mentorRepository the mentor repository
     * @throws IllegalArgumentException if the repository is {@code null}
     */
    public MentorService(MentorRepository mentorRepository) {
        if (mentorRepository == null) {
            throw new IllegalArgumentException("mentorRepository must not be null");
        }
        this.mentorRepository = mentorRepository;
    }

    /**
     * Creates a mentor.
     *
     * @param mentor the mentor to create
     * @return the saved mentor
     */
    public Mentor createMentor(Mentor mentor) {
        validateMentor(mentor);
        return mentorRepository.save(mentor);
    }

    /**
     * Finds a mentor by its identifier.
     *
     * @param id the mentor identifier
     * @return the matching mentor, if found
     */
    public Optional<Mentor> findById(Long id) {
        validateId(id);
        return mentorRepository.findById(id);
    }

    /**
     * Retrieves all mentors.
     *
     * @return all mentors
     */
    public List<Mentor> findAll() {
        return mentorRepository.findAll();
    }

    /**
     * Finds a mentor by its associated user identifier.
     *
     * @param userId the associated user identifier
     * @return the matching mentor, if found
     */
    public Optional<Mentor> findByUserId(Long userId) {
        validateOptionalId(userId, "userId");
        return mentorRepository.findByUserId(userId);
    }

    /**
     * Updates an existing mentor.
     *
     * @param mentor the mentor to update
     * @return the saved mentor
     */
    public Mentor updateMentor(Mentor mentor) {
        validateMentor(mentor);
        if (mentor.getId() == null) {
            throw new IllegalArgumentException("mentor id must not be null");
        }

        Optional<Mentor> existingMentor =
                mentorRepository.findById(mentor.getId());
        if (existingMentor.isEmpty()) {
            throw new IllegalArgumentException("mentor not found");
        }

        Mentor storedMentor = existingMentor.get();
        storedMentor.setUserId(mentor.getUserId());
        return mentorRepository.save(storedMentor);
    }

    /**
     * Deletes a mentor by its identifier.
     *
     * @param id the mentor identifier
     */
    public void deleteMentor(Long id) {
        validateId(id);
        mentorRepository.deleteById(id);
    }

    private void validateMentor(Mentor mentor) {
        if (mentor == null) {
            throw new IllegalArgumentException("mentor must not be null");
        }
        if (mentor.getId() != null) {
            mentor.setId(mentor.getId());
        }
        if (mentor.getUserId() != null) {
            mentor.setUserId(mentor.getUserId());
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must not be negative");
        }
    }

    private void validateOptionalId(Long id, String fieldName) {
        if (id != null && id < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative");
        }
    }
}
