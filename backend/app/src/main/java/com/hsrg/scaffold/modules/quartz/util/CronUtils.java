package com.hsrg.scaffold.modules.quartz.util;

import org.quartz.CronExpression;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.util.Date;

public final class CronUtils {
    private CronUtils() {
    }

    public static boolean isValid(String cron) {
        return StringUtils.hasText(cron) && CronExpression.isValidExpression(cron);
    }

    public static Date nextTriggerTime(String cron) {
        try {
            return new CronExpression(cron).getNextValidTimeAfter(new Date());
        } catch (ParseException e) {
            return null;
        }
    }
}
