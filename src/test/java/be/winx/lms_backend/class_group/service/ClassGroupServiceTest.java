package be.winx.lms_backend.class_group.service;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.domain.request.CreateClassGroupRequest;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.exception.ConflictException;
import be.winx.lms_backend.common.exception.ForbiddenException;
import be.winx.lms_backend.enrollment.repository.EnrollmentRepository;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassGroupServiceTest {

    @Mock
    private ClassGroupRepository classGroupRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ClassGroupService classGroupService;

    @Test
    void createClassGroup_whenDuplicateName_throwsForbiddenException() {
        UUID coachKeycloakId = UUID.randomUUID();
        when(userService.getUserByKeycloakId(coachKeycloakId))
                .thenReturn(new User(coachKeycloakId, "Test Coach", "coach@test.test", Role.COACH));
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
        when(userService.getUserByKeycloakId(studentKeycloakId))
                .thenReturn(new User(studentKeycloakId, "Test Student", "student@test.test", Role.STUDENT));

        assertThatThrownBy(() -> classGroupService.createClassGroup(studentKeycloakId, new CreateClassGroupRequest("JAVAFIN_2026_09")))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("User with keycloakId=" + studentKeycloakId + " is not allowed to create a class group.");
    }

    @Test
    void getClassGroupOverview_asCoachOfClass_returnsMembers() {
        User coach = savedUser(Role.COACH);
        User student = savedUser(Role.STUDENT);
        ClassGroup classGroup = savedClassGroup(coach);
        when(userService.getUserByKeycloakId(coach.getKeycloakId())).thenReturn(coach);
        when(classGroupRepository.findById(classGroup.getId())).thenReturn(Optional.of(classGroup));
        when(enrollmentRepository.findStudentsByClassGroupId(classGroup.getId())).thenReturn(List.of(student));

        ClassGroupOverview overview = classGroupService.getClassGroupOverview(coach.getKeycloakId(), classGroup.getId());

        assertThat(overview.coaches()).containsExactly(coach);
        assertThat(overview.students()).containsExactly(student);
    }

    @Test
    void getClassGroupOverview_asEnrolledStudent_returnsMembers() {
        User coach = savedUser(Role.COACH);
        User student = savedUser(Role.STUDENT);
        ClassGroup classGroup = savedClassGroup(coach);
        when(userService.getUserByKeycloakId(student.getKeycloakId())).thenReturn(student);
        when(classGroupRepository.findById(classGroup.getId())).thenReturn(Optional.of(classGroup));
        when(enrollmentRepository.existsByStudentIdAndClassGroupId(student.getId(), classGroup.getId())).thenReturn(true);
        when(enrollmentRepository.findStudentsByClassGroupId(classGroup.getId())).thenReturn(List.of(student));

        ClassGroupOverview overview = classGroupService.getClassGroupOverview(student.getKeycloakId(), classGroup.getId());

        assertThat(overview.coaches()).containsExactly(coach);
        assertThat(overview.students()).containsExactly(student);
    }

    @Test
    void getClassGroupOverview_whenNotAMember_throwsForbiddenException() {
        User coachOfClass = savedUser(Role.COACH);
        User otherCoach = savedUser(Role.COACH);
        ClassGroup classGroup = savedClassGroup(coachOfClass);
        when(userService.getUserByKeycloakId(otherCoach.getKeycloakId())).thenReturn(otherCoach);
        when(classGroupRepository.findById(classGroup.getId())).thenReturn(Optional.of(classGroup));
        when(enrollmentRepository.existsByStudentIdAndClassGroupId(otherCoach.getId(), classGroup.getId())).thenReturn(false);

        assertThatThrownBy(() -> classGroupService.getClassGroupOverview(otherCoach.getKeycloakId(), classGroup.getId()))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("User with keycloakId=" + otherCoach.getKeycloakId() + " is not a member of classGroup with id=" + classGroup.getId() + ".");
    }

    private static User savedUser(Role role) {
        User user = new User(UUID.randomUUID(), "Test " + role, UUID.randomUUID() + "@test.test", role);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        return user;
    }

    private static ClassGroup savedClassGroup(User coach) {
        ClassGroup classGroup = new ClassGroup("JAVAFIN_2026_09", coach);
        ReflectionTestUtils.setField(classGroup, "id", UUID.randomUUID());
        return classGroup;
    }
}