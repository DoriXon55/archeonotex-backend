package com.archeonotex.reminder.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.reminder.dto.CreateReminderInput
import com.archeonotex.reminder.dto.UpdateReminderInput
import com.archeonotex.reminder.models.Reminder
import com.archeonotex.reminder.services.ReminderService
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID


@Controller
class ReminderResolver(
    private val reminderService: ReminderService,
) {

    @QueryMapping
    fun getRemindersForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Reminder>
    {
        return reminderService.getRemindersForProject(projectId, principal.user)
    }

    @QueryMapping
    fun getReminder(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Reminder{
        return reminderService.getReminder(id, principal.user)
    }

    @MutationMapping
    fun createReminder(
        @Argument input: CreateReminderInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Reminder{
        return reminderService.createReminder(input, principal.user)
    }

    @MutationMapping
    fun updateReminder(
        @Argument id: UUID,
        @Argument input: UpdateReminderInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Reminder{
        return reminderService.updateReminder(id, input, principal.user)
    }

    @MutationMapping
    fun deleteReminder(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean
    {
        return reminderService.deleteReminder(id, principal.user)
    }



}