package id.minion.data.repository

import id.minion.data.datasource.UserDataSource
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.utils.PageRequest

/**
 * Implementation of the UserRepository interface.
 *
 * This class acts as a data repository, mediating between the domain layer
 * and the data source (e.g., database or external service).
 *
 * @property dataSource The underlying data source used for user operations.
 */
class UserRepositoryImpl(private val dataSource: UserDataSource) : UserRepository {
    /**
     * Retrieves all users from the data source.
     *
     * @return A list of all users.
     */
    override suspend fun findAll(id: Int) = dataSource.findAll(id)

    /**
     * Retrieves a paginated list of users from the data source.
     *
     * @param pageRequest The request object containing pagination details (page, size, etc.).
     * @return A list of users for the specified page.
     */
    override suspend fun findAll(id: Int, pageRequest: PageRequest) = dataSource.findAll(id, pageRequest)

    /**
     * Finds a user by their unique ID.
     *
     * @param id The ID of the user to find.
     * @return The found User object, or null if not found.
     */
    override suspend fun findById(id: Int) = dataSource.findById(id)

    /**
     * Finds a user by their email address.
     *
     * @param email The email address to search for.
     * @return The found User object, or null if not found.
     */
    override suspend fun findByEmail(email: String) = dataSource.findByEmail(email)

    /**
     * Creates a new user in the data source.
     *
     * @param user The User object to be created.
     * @return The created User object.
     */
    override suspend fun create(user: User) = dataSource.create(user)

    /**
     * Updates an existing user's details.
     *
     * @param id The ID of the user to update.
     * @param user The User object containing the updated data.
     * @return The updated User object.
     */
    override suspend fun update(id: Int, user: User) = dataSource.update(id, user)

    /**
     * Deletes a user by their ID.
     *
     * @param id The ID of the user to delete.
     * @return A boolean indicating if the deletion was successful.
     */
    override suspend fun delete(id: Int) = dataSource.delete(id)
}