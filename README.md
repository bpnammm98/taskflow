# Project CRUD Demo — CTEL Kids

Demo CRUD tài nguyên **"project"** bằng đúng stack trong bài dạy:
**Spring Boot 3 · Gradle · MyBatis · PostgreSQL** — kiến trúc 3 tầng
`Controller → Service → Mapper`. Dùng làm ví dụ chạy được đi kèm tài liệu ôn tập.

> Đây là một lát cắt của TaskFlow: một `project` chính là thực thể trung tâm mà
> mọi task sẽ gắn vào.

---

## 1. Cần gì để chạy

- **JDK 21** (project cấu hình toolchain Java 21)
- **Docker** (để chạy PostgreSQL nhanh) — hoặc một Postgres có sẵn

Không cần cài Gradle: đã có **Gradle Wrapper** (`./gradlew`).

## 2. Chạy trong 3 bước

```bash
# 1) Bật PostgreSQL (db=taskflow, user=taskflow, pass=taskflow)
docker compose up -d

# 2) Chạy ứng dụng — Flyway tự tạo bảng + seed dữ liệu mẫu khi khởi động
./gradlew bootRun          # Windows: gradlew.bat bootRun

# 3) Gọi thử API
curl http://localhost:8080/api/projects
```

Chạy test: `./gradlew test`

> Nếu dùng Postgres khác, override bằng biến môi trường:
> `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

## 3. API

| Method | Endpoint                              | Ý nghĩa                        | Status |
|--------|---------------------------------------|--------------------------------|--------|
| POST   | `/api/projects`                       | Tạo mới                        | 201    |
| GET    | `/api/projects`                       | Danh sách (lọc động)           | 200    |
| GET    | `/api/projects?status=ACTIVE`         | Lọc theo status                | 200    |
| GET    | `/api/projects?keyword=portal`        | Tìm theo tên/mô tả             | 200    |
| GET    | `/api/projects/{id}`                  | Lấy 1 project                  | 200/404|
| PUT    | `/api/projects/{id}`                  | Cập nhật                       | 200/404|
| DELETE | `/api/projects/{id}`                  | Xóa                            | 204/404|

File `requests.http` có sẵn tất cả request để bấm chạy trong IntelliJ / VS Code.

## 4. Cấu trúc — đối chiếu với bài học

Một request đi thẳng xuống các tầng, đúng "bản đồ lớn":

```
HTTP request
   │
   ▼
ProjectController      @RestController   → nhận & validate (@Valid)      [tầng Web]
   │
   ▼
ProjectService(Impl)   @Service          → business logic, @Transactional [tầng Logic]
   │
   ▼
ProjectMapper          @Mapper           → MyBatis gọi SQL               [tầng Data]
   │  (ProjectMapper.xml: #{} an toàn, resultMap, dynamic SQL)
   ▼
PostgreSQL             bảng project + index idx_project_status
```

```
src/main/java/vn/ctel/kids/demo/
├── controller/ProjectController.java        # tầng Web
├── service/ProjectService.java              # interface (cho DI)
├── service/impl/ProjectServiceImpl.java     # business logic + @Transactional
├── mapper/ProjectMapper.java                # @Mapper interface (chỉ khai báo)
├── domain/Project.java, ProjectStatus.java  # POJO + enum
├── dto/ProjectRequest.java, ProjectResponse.java   # DTO ở biên
└── exception/                               # @RestControllerAdvice
src/main/resources/
├── application.yml                          # datasource, MyBatis, Flyway
├── mapper/ProjectMapper.xml                 # SQL thật nằm ở đây
└── db/migration/                            # Flyway: V1 schema, V2 seed
```

### Các điểm trong bài học được minh họa ở đâu

| Khái niệm                     | Xem file                                              |
|-------------------------------|-------------------------------------------------------|
| Dependency Injection          | Constructor trong `ProjectServiceImpl`, `ProjectController` |
| Phân tầng + DTO ở biên        | `dto/ProjectRequest`, `ProjectResponse`               |
| `@Transactional`              | `ProjectServiceImpl`                                   |
| Validation (`@Valid`)         | `ProjectRequest` + `GlobalExceptionHandler`           |
| Exception handling gom 1 chỗ  | `exception/GlobalExceptionHandler`                    |
| MyBatis: `#{}` an toàn        | `ProjectMapper.xml` (mọi tham số dùng `#{}`)          |
| MyBatis: `resultMap`          | `ProjectMapper.xml`                                   |
| MyBatis: Dynamic SQL          | `<where>/<if>` trong `search`                         |
| Postgres: index               | `V1__create_project_table.sql` (`idx_project_status`) |
| Migration (Flyway)            | `db/migration/`                                       |

Bật log để **thấy câu SQL MyBatis chạy** (đã cấu hình sẵn ở mức debug cho package
`vn.ctel.kids.demo.mapper` trong `application.yml`).

## 5. Bài tập mở rộng cho Kids

1. **Thêm field `priority`** (LOW/MEDIUM/HIGH): sửa enum, migration `V3`, DTO, XML.
2. **Phân trang** cho `GET /api/projects` (thêm `page`, `size`, `LIMIT/OFFSET`).
3. **`EXPLAIN ANALYZE`**: chạy `SELECT * FROM project WHERE status='ACTIVE'`,
   rồi `DROP INDEX idx_project_status`, chạy lại — so `Index Scan` vs `Seq Scan`.
4. **Test tầng Web**: viết `@WebMvcTest` cho `ProjectController` với MockMvc.
5. **Chuyển 1 query sang dùng `${}` rồi thử SQL injection** — để hiểu vì sao
   luôn phải dùng `#{}`. (Nhớ đổi lại sau khi thử!)
