package com.reinsurance.utils;

import java.util.Date;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

public class ReDateUtil extends cn.hutool.core.date.DateUtil {

	/**
	 * 获取指定年月的第一天
	 * @param year
	 * @param month
	 * @return
	 */
	public static Date getFirstDayOfMonth(int year, int month) {
		return beginOfDay(parseDate(year + "-" + String.format("%02d", month) + "-01")).toJdkDate();
	}
	
	/**
	 * 获取指定年月的最后一天
	 * @param year
	 * @param month
	 * @return
	 */
	public static Date getLastDayOfMonth(int year, int month) {
		return ReDateUtil.endOfDay(ReDateUtil.endOfMonth(getFirstDayOfMonth(year, month))).toJdkDate();
	}
	
	/**
	 * 获取指定年月的最后一天，返回yyyyMMdd格式
	 * @param year
	 * @param month
	 * @return
	 */
	public static String getLastDayOfMonthPath(int year, int month) {
		return format(getLastDayOfMonth(year, month), DatePattern.PURE_DATE_PATTERN);
	}
	
	/**
	 * 获取指定年月的上月最后一天，返回yyyyMMdd格式
	 * @param year
	 * @param month
	 * @return
	 */
	public static String getLastDayOfLastMonthPath(int year, int month) {
		return format(DateUtil.offsetDay(getFirstDayOfMonth(year, month), -1), DatePattern.PURE_DATE_PATTERN);
	}
	
}
