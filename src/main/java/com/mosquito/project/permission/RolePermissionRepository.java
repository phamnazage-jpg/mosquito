package com.mosquito.project.permission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色权限关联Repository
 */
@Repository
public interface RolePermissionRepository extends JpaRepository<SysRolePermission, Long> {

    /**
     * 根据角色ID查询所有权限ID
     */
    List<SysRolePermission> findByRoleId(Long roleId);

    /**
     * 根据角色ID查询所有权限代码
     */
    @Query("SELECT p.permissionCode FROM SysRolePermission rp JOIN SysPermission p ON rp.permissionId = p.id WHERE rp.roleId = :roleId")
    List<String> findPermissionCodesByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据角色代码查询所有权限代码
     */
    @Query("SELECT p.permissionCode FROM SysRolePermission rp JOIN SysPermission p ON rp.permissionId = p.id JOIN SysRole r ON rp.roleId = r.id WHERE r.roleCode = :roleCode")
    List<String> findPermissionCodesByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 检查角色是否拥有指定权限
     */
    boolean existsByRoleIdAndPermissionId(Long roleId, Long permissionId);

    /**
     * 删除角色权限关联
     */
    void deleteByRoleIdAndPermissionId(Long roleId, Long permissionId);

    /**
     * 删除角色所有权限关联
     */
    void deleteByRoleId(Long roleId);
}
