package id.minion.domain.repository

import id.minion.domain.model.User
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

/**
 * Repository for managing user data operations.
 *
 * This interface provides methods for CRUD operations and searching users.
 */
interface UserRepository {
    /**
     * Retrieves all users from the system.
     *
     * @param id The ID of the user (Note: This parameter seems redundant for a full list, but kept for signature consistency).
     * @return A list of all users.
     */
    suspend fun findAll(id: Int): List<User>

    /**
     * Retrieves a paginated list of users.
     *
     * @param id The ID of the user (Note: This parameter seems redundant for a full list, but kept for signature consistency).
     * @param pageRequest The request object containing pagination details (page, size, etc.).
     * @return A paged response containing the list of users.
     */
    suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<User>

    /**
     * Finds a user by their unique ID.
     *
     * @param id The ID of the user to find.
     * @return The found User object, or null if not found.
     */
    suspend fun findById(id: Int): User?

    /**
     * Finds a user by their email address.
     *
     * @param email The email address to search for.
     * @return The found User object, or null if not found.
     */
    suspend fun findByEmail(email: String): User?

    /**
     * Creates a new user in the system.
     *
     * @param user The User object to be created.
     * @return The created User object.
     */
    suspend fun create(user: User): User

    /**
     * Updates a child user's details, scoped to the requesting parent.
     *
     * @param childId The ID of the child user to update.
     * @param parentId The ID of the requesting parent (admin).
     * @param user The User object containing the updated data.
     * @return The updated User object, or null if no matching child was found.
     */
    suspend fun update(childId: Int, parentId: Int, user: User): User?

    /**
     * Deletes a child user, scoped to the requesting parent.
     *
     * @param childId The ID of the child user to delete.
     * @param parentId The ID of the requesting parent (admin).
     * @return A boolean indicating if a matching child was deleted.
     */
    suspend fun delete(childId: Int, parentId: Int): Boolean
}