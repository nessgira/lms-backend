package be.winx.lms_backend.class_group.service;

import be.winx.lms_backend.class_group.domain.ClassGroup;
import be.winx.lms_backend.class_group.domain.request.CreateClassGroupRequest;
import be.winx.lms_backend.class_group.repository.ClassGroupRepository;
import be.winx.lms_backend.common.exception.ConflictException;
import be.winx.lms_backend.common.exception.ForbiddenException;
import be.winx.lms_backend.common.exception.NotFoundException;
import be.winx.lms_backend.user.domain.Role;
import be.winx.lms_backend.user.domain.User;
import be.winx.lms_backend.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ClassGroupService {

    private static final Logger log = LoggerFactory.getLogger(ClassGroupService.class);

    private final ClassGroupRepository classGroupRepository;
    private final UserService userService;

    public ClassGroupService(ClassGroupRepository classGroupRepository, UserService userService) {
        this.classGroupRepository = classGroupRepository;
        this.userService = userService;
    }

    @Transactional
    public ClassGroup createClassGroup(UUID userKeycloakId, CreateClassGroupRequest createClassGroupRequest) {
        log.info("createClassGroup called for keycloakId={}", userKeycloakId);

        User coach = userService.getUserByKeycloakId(userKeycloakId);

        if (!coach.hasRole(Role.COACH)) {
            throw new ForbiddenException("User with keycloakId=" + userKeycloakId + " is not allowed to create a class group.");
        }

        if (classGroupRepository.existsByName(createClassGroupRequest.name())) {
            throw new ConflictException("A class-group with name " + createClassGroupRequest.name() + " already exists.");
        }

        ClassGroup createdClassGroup = classGroupRepository.save(new ClassGroup(createClassGroupRequest.name(), coach));

        log.info("New class group {} created", createdClassGroup.getId());

        return createdClassGroup;
    }

    public ClassGroup getClassGroupById(UUID classGroupId) {
        log.info("getClassGroupById called for classGroupId={}", classGroupId);

        return classGroupRepository.findById(classGroupId)
                .orElseThrow(() -> NotFoundException.classGroupNotFound(classGroupId));
    }

    public List<ClassGroup> getAllClassGroups() {
        log.info("getAllClassGroups called");

        return classGroupRepository.findAll();
    }
}
