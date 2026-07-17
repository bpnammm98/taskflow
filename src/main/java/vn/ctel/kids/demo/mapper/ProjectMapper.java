package vn.ctel.kids.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import vn.ctel.kids.demo.domain.Project;
import vn.ctel.kids.demo.domain.ProjectStatus;

import java.util.List;
import java.util.Optional;

/**
 * Tầng Data Access dùng MyBatis.
 * <p>
 * Interface này chỉ khai báo phương thức — câu SQL thật nằm trong
 * {@code resources/mapper/ProjectMapper.xml} (namespace = FQN của interface này).
 * <p>
 * Nhờ {@code mybatis-spring-boot-starter}, mọi interface gắn {@code @Mapper}
 * được quét và đăng ký tự động, không cần {@code @MapperScan}.
 */
@Mapper
public interface ProjectMapper {

    /**
     * Thêm mới. Dùng {@code useGeneratedKeys} trong XML để lấy id do DB sinh ra
     * và gán ngược vào {@code project.id}.
     */
    int insert(Project project);

    /** Tìm theo id. Trả Optional để tầng trên xử lý "không tìm thấy" tường minh. */
    Optional<Project> findById(@Param("id") Long id);

    /**
     * Tìm kiếm động: lọc theo status và/hoặc keyword (khớp tên/mô tả).
     * Cả hai đều có thể null → XML dùng dynamic SQL ({@code <where>}, {@code <if>}).
     */
    List<Project> search(@Param("status") ProjectStatus status,
                         @Param("keyword") String keyword);

    /** Cập nhật. Trả số dòng bị ảnh hưởng (0 nghĩa là id không tồn tại). */
    int update(Project project);

    /** Xóa theo id. Trả số dòng bị ảnh hưởng. */
    int deleteById(@Param("id") Long id);
}
