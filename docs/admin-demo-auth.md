# Admin 演示模式与鉴权接入说明

## 演示模式
- 未登录默认进入演示管理员视图。
- 登录页提供“一键登录（演示管理员）”。
- 顶部角色切换器支持管理员/运营/只读，便于验证权限与菜单差异。

## 后续接入真实鉴权
1. 实现新的 AuthAdapter（如 RealAuthAdapter）：
   - 使用后端登录/注册接口获取 token 与用户信息。
2. 在 `stores/auth.ts` 中切换为 RealAuthAdapter。
3. 在 `services/api/ApiDataService.ts` 中接入真实 API 调用。
4. 保持服务接口返回结构与演示服务一致，减少页面改动。

## 注意
- 当前演示数据来自 `frontend/admin/src/services/demo/DemoDataService.ts`。
- 权限矩阵在 `frontend/admin/src/auth/roles.ts`。
