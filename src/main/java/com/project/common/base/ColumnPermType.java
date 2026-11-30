package com.project.common.base;

/**
 * RBAC 字段权限 5 类（与前端 columnPermType、seed_business_field_permissions 一致）。
 */
public enum ColumnPermType {

	HIDDEN(1, "HIDDEN", "完全隐藏"),
	DESENSITIZE(2, "DESENSITIZE", "脱敏展示"),
	READ(3, "READ", "仅可读"),
	READ_EDIT(4, "READ_EDIT", "可读+新增+编辑"),
	FORBIDDEN_WRITE(5, "FORBIDDEN_WRITE", "可读+新增可填+编辑禁改");

	private final int code;
	private final String key;
	private final String label;

	ColumnPermType(int code, String key, String label) {
		this.code = code;
		this.key = key;
		this.label = label;
	}

	public int getCode() {
		return code;
	}

	public String getKey() {
		return key;
	}

	public String getLabel() {
		return label;
	}

	public static ColumnPermType fromCode(Integer code) {
		if (code == null) {
			return null;
		}
		for (ColumnPermType type : values()) {
			if (type.code == code) {
				return type;
			}
		}
		return null;
	}

	public static int migrateLegacyGrant(boolean hasOldRead, boolean hasOldWrite) {
		if (hasOldRead && hasOldWrite) {
			return READ_EDIT.code;
		}
		if (hasOldRead) {
			return READ.code;
		}
		if (hasOldWrite) {
			return READ_EDIT.code;
		}
		return READ.code;
	}

	public static boolean isLegacyReadWriteModel(int permissionType) {
		return permissionType == 1 || permissionType == 2;
	}

	public static boolean allowsRead(int permissionType) {
		ColumnPermType type = fromCode(permissionType);
		return type != null && type != HIDDEN;
	}

	/** 新增场景是否允许写入 */
	public static boolean allowsCreateWrite(int permissionType) {
		ColumnPermType type = fromCode(permissionType);
		return type == READ_EDIT || type == FORBIDDEN_WRITE;
	}

	/** 编辑/更新场景是否允许写入（仅全读写） */
	public static boolean allowsUpdateEdit(int permissionType) {
		return fromCode(permissionType) == READ_EDIT;
	}

	public static boolean requiresDesensitize(int permissionType) {
		return fromCode(permissionType) == DESENSITIZE;
	}
}
