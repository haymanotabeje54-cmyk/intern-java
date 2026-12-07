package internshipmanagement.domain;

/**
 * Application-supplied role-to-operation authorization policy.
 *
 * The project does not define a permission matrix, so the safe default is to
 * reject every operation until an approved policy is supplied.
 */
@FunctionalInterface
public interface PermissionPolicy {

    /**
     * Determines whether the supplied role may perform an operation.
     *
     * @param role role loaded from the authenticated server-side session
     * @param operation application operation identifier
     * @return whether the operation is permitted
     */
    boolean allows(String role, String operation);

    /**
     * Returns a policy that denies every operation.
     *
     * @return deny-all policy
     */
    static PermissionPolicy denyAll() {
        return (role, operation) -> false;
    }
}
