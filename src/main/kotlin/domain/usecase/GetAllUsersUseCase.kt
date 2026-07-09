package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

/**
 * Use case responsible for retrieving user lists.
 *
 * Provides methods for fetching all users or fetching users with pagination.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class GetAllUsersUseCase(private val repository: UserRepository) {
    /**
     * Retrieves all users without pagination.
     *
     * @param id The ID parameter (kept for signature consistency).
     * @return A list of all users.
     */
    suspend operator fun invoke(id: Int): List<User> = repository.findAll(id)

    /**
     * Retrieves a paginated list of users.
     *
     * @param id The ID parameter (kept for signature consistency).
     * @param page The page number to retrieve (1-based).
     * @param limit The number of items per page.
     * @return A PagedResponse containing the list of users and pagination metadata.
     */
    suspend operator fun invoke(id: Int, page: Int, limit: Int): PagedResponse<User> =
        repository.findAll(id, PageRequest(page, limit))
}