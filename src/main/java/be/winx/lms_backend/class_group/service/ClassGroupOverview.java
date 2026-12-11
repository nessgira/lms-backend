package be.winx.lms_backend.class_group.service;

import be.winx.lms_backend.user.domain.User;

import java.util.List;
import java.util.UUID;

/**
 * Everything the class overview shows: the class and its members.
 * Built inside the service transaction, so the mapper never touches lazy collections.
 */
public record ClassGroupOverview(
        UUID id,
        String name,
        List<User> coaches,
        List<User> students
) {
}