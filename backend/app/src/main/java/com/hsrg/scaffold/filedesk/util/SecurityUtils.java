package com.hsrg.scaffold.filedesk.util;

import com.hsrg.scaffold.common.exception.BizException;
import com.hsrg.scaffold.filedesk.security.AccountAuth;
import com.hsrg.scaffold.filedesk.security.UserPrincipal;
import com.hsrg.scaffold.modules.system.service.PermissionService;
import com.hsrg.scaffold.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 把脚手架登录用户翻译成网盘按钮权限。权限码来自菜单按钮，机构范围来自 JWT 的 orgId。
 */
@Component("fileDeskSecurity")
public class SecurityUtils {

    private static final String ATTR = "filedesk.permSnapshot";
    private static final String MENU_PATH = "/file";

    private static PermissionService permissionService;

    @Autowired
    public void setPermissionService(PermissionService permissionService) {
        SecurityUtils.permissionService = permissionService;
    }

    public static LoginUser loginUser() {
        return com.hsrg.scaffold.common.utils.SecurityUtils.getLoginUser();
    }

    public static String currentOrgId() {
        LoginUser user = requireLogin();
        if (!StringUtils.hasText(user.getOrgId())) {
            throw new BizException("当前账号没有所属机构，无法使用文件管理");
        }
        return user.getOrgId();
    }

    public static String currentUsername() {
        return requireLogin().getUsername();
    }

    public static UserPrincipal currentUserOrNull() {
        LoginUser user = loginUser();
        if (user == null || !StringUtils.hasText(user.getOrgId())) {
            return null;
        }
        return new UserPrincipal(user.getUsername(), "", authCsv());
    }

    public static void requireBrowse() {
        requireLogin();
        if (com.hsrg.scaffold.common.utils.SecurityUtils.isSuperAdmin()) {
            return;
        }
        if (!snapshot().menu()) {
            throw new BizException("没有文件管理权限");
        }
    }

    public static void requireAuth(AccountAuth auth) {
        requireBrowse();
        UserPrincipal principal = currentUserOrNull();
        if (principal == null || !principal.hasAuth(auth)) {
            throw new BizException("没有权限执行此操作");
        }
    }

    private static LoginUser requireLogin() {
        LoginUser user = loginUser();
        if (user == null || !StringUtils.hasText(user.getUsername())) {
            throw new BizException(401, "mustLogin");
        }
        return user;
    }

    private static String authCsv() {
        if (com.hsrg.scaffold.common.utils.SecurityUtils.isSuperAdmin()) {
            return AccountAuth.ALL;
        }
        List<String> codes = snapshot().codes();
        List<String> names = new ArrayList<>();
        if (codes.contains("file:folder:add")) names.add(AccountAuth.CREATE_NEW_FOLDER.name());
        if (codes.contains("file:upload")) names.add(AccountAuth.UPLOAD_FILES.name());
        if (codes.contains("file:delete")) names.add(AccountAuth.DELETE_FILE_OR_FOLDER.name());
        if (codes.contains("file:rename")) names.add(AccountAuth.RENAME_FILE_OR_FOLDER.name());
        if (codes.contains("file:download")) names.add(AccountAuth.DOWNLOAD_FILES.name());
        if (codes.contains("file:move")) names.add(AccountAuth.MOVE_FILES.name());
        return String.join(",", names);
    }

    private static Snapshot snapshot() {
        HttpServletRequest request = currentRequest();
        if (request != null) {
            Object cached = request.getAttribute(ATTR);
            if (cached instanceof Snapshot snapshot) {
                return snapshot;
            }
        }
        if (permissionService == null) {
            return new Snapshot(false, List.of());
        }
        Map<String, Object> map = permissionService.getUserPermissionByToken();
        boolean menu = containsPath(map.get("menu"), MENU_PATH);
        List<String> codes = permissionService.getPermCode();
        Snapshot snapshot = new Snapshot(menu, codes == null ? List.of() : List.copyOf(codes));
        if (request != null) {
            request.setAttribute(ATTR, snapshot);
        }
        return snapshot;
    }

    private static boolean containsPath(Object node, String path) {
        if (node instanceof List<?> list) {
            for (Object item : list) {
                if (containsPath(item, path)) {
                    return true;
                }
            }
            return false;
        }
        if (node instanceof Map<?, ?> map) {
            if (path.equals(map.get("path"))) {
                return true;
            }
            return containsPath(map.get("children"), path);
        }
        return false;
    }

    private static HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest();
        }
        return null;
    }

    private record Snapshot(boolean menu, List<String> codes) {}
}
