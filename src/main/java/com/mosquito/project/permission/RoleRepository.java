package com.mosquito.project.permission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 角色Repository
 */
@Repository
public interface RoleRepository extends JpaRepository<SysRole, Long> {

    /**
     * 根据角色代码查询
     */
    Optional<SysRole> findByRoleCode(String roleCode);

    /**
     * 检查角色代码是否存在
     */
    boolean existsByRoleCode(String roleCode);

    /**
     * 根据角色代码查询（排除已删除）
     * 使用原生SQL查询避免Hibernate属性解析问题。
     */
    @Query(value = "SELECT * FROM sys_role WHERE role_code = :roleCode AND deleted = :deleted", nativeQuery = true)
    Optional<SysRole> findByRoleCodeAndDeleted(@Param("roleCode") String roleCode, @Param("deleted") Integer deleted);
}
