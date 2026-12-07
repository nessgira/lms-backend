package be.winx.lms_backend.class_group.service;

import be.winx.lms_backend.class_group.domain.request.CreateClassGroupRequest;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.exception.ConflictException;
import be.winx.lms_backend.common.exception.ForbiddenException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassGroupServiceTest {

    @Mock
    private ClassGroupRepository classGroupRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ClassGroupService classGroupService;

    @Test
    void createClassGroup_whenDuplicateName_throwsForbiddenException() {
        UUID coachKeycloakId = UUID.randomUUID();
        when(userRepository.findByKeycloakId(eq(coachKeycloakId)))
                .thenReturn(Optional.of(new User(coachKeycloakId, "Test Coach", "coach@test.test", Role.COACH)));
        String duplicateName = "JAVAFIN_2026_09";
        when(classGroupRepository.existsByName(eq(duplicateName)))
                .thenReturn(true);

        assertThatThrownBy(() -> classGroupService.createClassGroup(coachKeycloakId, new CreateClassGroupRequest(duplicateName)))
                .isInstanceOf(ConflictException.class)
                .hasMessage("A class-group with name " + duplicateName + " already exists.");
    }

    @Test
    void createClassGroup_whenUserIsNotACoach_throwsForbiddenException() {
        UUID studentKeycloakId = UUID.randomUUID();
        when(userRepository.findByKeycloakId(eq(studentKeycloakId)))
                .thenReturn(Optional.of(new User(studentKeycloakId, "Test Student", "student@test.test", Role.STUDENT)));

        assertThatThrownBy(() -> classGroupService.createClassGroup(studentKeycloakId, new CreateClassGroupRequest("JAVAFIN_2026_09")))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("User with keycloakId=" + studentKeycloakId + " is not allowed to create a class group.");
    }
}