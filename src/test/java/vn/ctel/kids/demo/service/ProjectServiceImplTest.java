package vn.ctel.kids.demo.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vn.ctel.kids.demo.domain.Project;
import vn.ctel.kids.demo.domain.ProjectStatus;
import vn.ctel.kids.demo.dto.ProjectRequest;
import vn.ctel.kids.demo.dto.ProjectResponse;
import vn.ctel.kids.demo.exception.ResourceNotFoundException;
import vn.ctel.kids.demo.mapper.ProjectMapper;
import vn.ctel.kids.demo.service.impl.ProjectServiceImpl;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit test cho tầng Service — KHÔNG cần chạy DB hay Spring context.
 * ProjectMapper được thay bằng mock, nên test rất nhanh và chỉ kiểm tra logic.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void create_shouldInsertThenReturnSavedProject() {
        ProjectRequest request = new ProjectRequest(
                "Test Project", "mô tả", ProjectStatus.ACTIVE, "nam", null, null);

        // Giả lập: insert gán id = 42 cho project
        doAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setId(42L);
            return 1;
        }).when(projectMapper).insert(any(Project.class));

        // Giả lập: đọc lại theo id trả về bản ghi đầy đủ
        Project saved = new Project();
        saved.setId(42L);
        saved.setName("Test Project");
        saved.setStatus(ProjectStatus.ACTIVE);
        saved.setOwner("nam");
        when(projectMapper.findById(42L)).thenReturn(Optional.of(saved));

        ProjectResponse result = projectService.create(request);

        assertThat(result.id()).isEqualTo(42L);
        assertThat(result.name()).isEqualTo("Test Project");
        verify(projectMapper).insert(any(Project.class));
    }

    @Test
    void getById_shouldThrow_whenNotFound() {
        when(projectMapper.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void update_shouldThrow_whenNoRowAffected() {
        ProjectRequest request = new ProjectRequest(
                "X", null, null, "nam", null, null);
        when(projectMapper.update(any(Project.class))).thenReturn(0);

        assertThatThrownBy(() -> projectService.update(1L, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(projectMapper, never()).findById(eq(1L));
    }

    @Test
    void delete_shouldThrow_whenNoRowAffected() {
        when(projectMapper.deleteById(7L)).thenReturn(0);

        assertThatThrownBy(() -> projectService.delete(7L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
