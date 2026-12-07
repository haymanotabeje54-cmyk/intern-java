package internshipmanagement.infrastructure;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.database.*;

import java.util.Optional;
import java.util.UUID;

/**
 * Runs integration checks for {@link MentorRepositoryJDBC} against MySQL.
 */
public class MentorRepositoryJDBCTest {

    public static void main(String[] args) {
        UserRepositoryJDBC userRepository = new UserRepositoryJDBC();
        MentorRepositoryJDBC mentorRepository =
                new MentorRepositoryJDBC();

        String uniqueSuffix = UUID.randomUUID().toString();
        User firstUser = new User(
                null,
                "JDBC Mentor Test User One",
                "jdbc-mentor-one-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");
        User secondUser = new User(
                null,
                "JDBC Mentor Test User Two",
                "jdbc-mentor-two-" + uniqueSuffix + "@example.com",
                "TEST_HASH_NOT_A_REAL_PASSWORD",
                "STUDENT");

        Long firstUserId = null;
        Long secondUserId = null;
        Long mentorId = null;

        try {
            firstUserId = userRepository.save(firstUser).getId();
            require(firstUserId != null,
                    "First user's ID was not generated.");
            secondUserId = userRepository.save(secondUser).getId();
            require(secondUserId != null,
                    "Second user's ID was not generated.");
            System.out.println("1. Save temporary users: SUCCESS");

            Mentor mentor = new Mentor(null, firstUserId);
            Mentor savedMentor = mentorRepository.save(mentor);
            mentorId = savedMentor.getId();
            require(mentorId != null,
                    "Mentor ID was not generated.");
            Long expectedMentorId = mentorId;
            System.out.println("2. Save mentor with generated ID: SUCCESS");

            Optional<Mentor> foundById =
                    mentorRepository.findById(mentorId);
            require(foundById.isPresent()
                            && firstUserId.equals(
                                    foundById.get().getUserId()),
                    "Mentor was not found by ID with the expected user ID.");
            System.out.println("3. Find mentor by ID: SUCCESS");

            boolean includedInAll = mentorRepository.findAll()
                    .stream()
                    .anyMatch(found ->
                            expectedMentorId.equals(found.getId()));
            require(includedInAll,
                    "Mentor was not included in findAll().");
            System.out.println("4. Find all mentors: SUCCESS");

            Optional<Mentor> foundByFirstUserId =
                    mentorRepository.findByUserId(firstUserId);
            require(foundByFirstUserId.isPresent()
                            && expectedMentorId.equals(
                                    foundByFirstUserId.get().getId()),
                    "Mentor was not found by the first user's ID.");
            System.out.println("5. Find mentor by first user ID: SUCCESS");

            mentor.setUserId(secondUserId);
            mentorRepository.save(mentor);
            Optional<Mentor> updatedMentor =
                    mentorRepository.findById(mentorId);
            require(updatedMentor.isPresent()
                            && secondUserId.equals(
                                    updatedMentor.get().getUserId()),
                    "Mentor user ID update failed.");
            System.out.println("6. Update mentor user ID: SUCCESS");

            Optional<Mentor> foundBySecondUserId =
                    mentorRepository.findByUserId(secondUserId);
            require(foundBySecondUserId.isPresent()
                            && expectedMentorId.equals(
                                    foundBySecondUserId.get().getId()),
                    "Mentor was not found by the second user's ID.");
            System.out.println("7. Find mentor by second user ID: SUCCESS");

            require(mentorRepository.findByUserId(null).isEmpty(),
                    "findByUserId(null) should return Optional.empty().");
            System.out.println("8. Null user ID handling: SUCCESS");

            mentorRepository.deleteById(mentorId);
            require(mentorRepository.findById(mentorId).isEmpty(),
                    "Mentor still exists after deletion.");
            mentorId = null;
            System.out.println("9. Delete mentor: SUCCESS");
        } finally {
            if (mentorId != null) {
                mentorRepository.deleteById(mentorId);
            }
            if (firstUserId != null) {
                userRepository.deleteById(firstUserId);
            }
            if (secondUserId != null) {
                userRepository.deleteById(secondUserId);
            }
        }

        System.out.println("ALL MENTOR JDBC CHECKS PASSED!");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
