package com.absensi.simkuliahbackend.repository;

import com.absensi.simkuliahbackend.model.entity.CourseClass;
import com.absensi.simkuliahbackend.model.entity.Enrollment;
import com.absensi.simkuliahbackend.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    @Query(
        nativeQuery = true,
        value = """
                    SELECT 
                        (SELECT COUNT(e1.course_class_id) FROM Enrollment e1 WHERE e1.student_id = :studentId) = :listSize
                    AND
                        (SELECT COUNT(e2.course_class_id) FROM Enrollment e2 WHERE e2.student_id = :studentId AND e2.course_class_id IN (:courseClassIds)) = :listSize
            """
    )
    boolean isEnrollmentIdentical(
        @Param("studentId") UUID studentId,
        @Param("courseClassIds") List<UUID> courseClassIds,
        @Param("listSize") Integer listSize
    );

    Page<Enrollment> findByStudent(User user, Pageable pageable);

    Page<Enrollment> findByCourseClass(CourseClass courseClass, Pageable pageable);

    boolean existsByStudentIdAndCourseClassId(UUID studentId, UUID courseClassId);

    List<Enrollment> findByCourseClassId(UUID courseClassId);

    List<Enrollment> findByStudentId(UUID id);
}
