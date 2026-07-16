package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

/**
 * Use case responsible for deleting a user account.
 *
 * It ensures the user exists before proceeding with the deletion.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class DeleteUserUseCase(private val repository: UserRepository) {
    /**
     * Executes the child-user deletion process, scoped to the requesting parent.
     *
     * Deletes [childId] only when it belongs to a user referred by [parentId]. If no
     * matching child is found (either it does not exist or belongs to another parent),
     * a NotFound exception is thrown.
     *
     * @param parentId The ID of the requesting parent (admin).
     * @param childId The ID of the child user to delete.
     * @return True if the child was successfully deleted.
     * @throws AppException.NotFound if no matching child is found for the parent.
     */
    suspend operator fun invoke(parentId: Int, childId: Int): Boolean {
        if (!repository.delete(childId, parentId)) {
            throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
        }
        return true
    }
}