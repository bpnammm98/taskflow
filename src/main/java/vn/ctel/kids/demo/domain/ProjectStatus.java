package vn.ctel.kids.demo.domain;

/**
 * Trạng thái của một project.
 * <p>
 * Lưu trong DB dưới dạng varchar. MyBatis mặc định map enum &lt;-&gt; varchar
 * bằng tên hằng số ({@code name()}) qua EnumTypeHandler, nên không cần cấu hình thêm.
 */
public enum ProjectStatus {
    PLANNING,
    ACTIVE,
    ON_HOLD,
    COMPLETED,
    ARCHIVED
}
