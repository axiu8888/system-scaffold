package com.hsrg.system.filedesk.security;

/**
 * 网盘按钮权限枚举：将后端权限码映射为前端可判断的按钮权限。
 */
public enum AccountAuth {
    CREATE_NEW_FOLDER,
    UPLOAD_FILES,
    DELETE_FILE_OR_FOLDER,
    RENAME_FILE_OR_FOLDER,
    DOWNLOAD_FILES,
    MOVE_FILES;

    public static final String ALL = "CREATE_NEW_FOLDER,UPLOAD_FILES,DELETE_FILE_OR_FOLDER,RENAME_FILE_OR_FOLDER,DOWNLOAD_FILES,MOVE_FILES";
}
