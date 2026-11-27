package com.hsrg.scaffold.modules.quartz.constant;

public final class QuartzConstants {
    private QuartzConstants() {
    }

    public static final String JOB_DATA_KEY = "SCAFFOLD_QUARTZ_JOB";
    public static final String DEFAULT_GROUP = "DEFAULT";

    /** 正常 */
    public static final int STATUS_NORMAL = 0;
    /** 暂停 */
    public static final int STATUS_PAUSE = -1;

    public static final int CONCURRENT_ALLOW = 1;
    public static final int CONCURRENT_DISALLOW = 0;

    public static final int LOG_SUCCESS = 0;
    public static final int LOG_FAIL = 1;

    public static final int MISFIRE_DEFAULT = 0;
    public static final int MISFIRE_IGNORE_MISFIRES = 1;
    public static final int MISFIRE_FIRE_AND_PROCEED = 2;
    public static final int MISFIRE_DO_NOTHING = 3;
}
