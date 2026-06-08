package com.reinsurance.utils;

import java.util.List;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.PropertyNamingStrategy;
import com.alibaba.fastjson2.filter.NameFilter;

public class ReinsuJsonUtil {
	
	/**
	 * 获取对象的JSON串，将字段转换为蛇形命名法
	 * @param obj
	 * @return
	 */
	public static String toSnakeCaseJsonString(Object obj) {
        return JSON.toJSONString(obj, NameFilter.of(PropertyNamingStrategy.SnakeCase), JSONWriter.Feature.LargeObject, JSONWriter.Feature.WriteBigDecimalAsPlain, JSONWriter.Feature.WriteMapNullValue);
	}
	
	/**
	 * 获取对象的JSON串，将字段转换为驼峰命名法
	 * @param obj
	 * @return
	 */
	public static String toCamelCaseJsonString(Object obj) {
        return JSON.toJSONString(obj, NameFilter.of(PropertyNamingStrategy.CamelCase), JSONWriter.Feature.LargeObject, JSONWriter.Feature.WriteBigDecimalAsPlain, JSONWriter.Feature.WriteMapNullValue);
	}
	/**
	 * 获取对象的JSON串
	 * @param obj
	 * @return
	 */
	public static String toJsonString(Object obj) {
        return JSON.toJSONString(obj, JSONWriter.Feature.LargeObject, JSONWriter.Feature.WriteBigDecimalAsPlain);
	}
	
	/**
	 * 获取对象的JSON串
	 * @param obj
	 * @return
	 */
	public static String toUpperCaseJsonString(Object obj) {
        return JSON.toJSONString(obj, NameFilter.of(PropertyNamingStrategy.UpperCaseWithUnderScores), JSONWriter.Feature.LargeObject, JSONWriter.Feature.WriteBigDecimalAsPlain);
	}
	
	/**
	 * 
	 * @param <T>
	 * @param text
	 * @param clazz
	 * @return
	 */
	public static <T> List<T> parseArray(String text, Class<T> clazz) {
        return JSON.parseArray(text, clazz, JSONReader.Feature.SupportSmartMatch);
    }
	
	/**
	 * 
	 * @param <T>
	 * @param text
	 * @param clazz
	 * @return
	 */
    public static <T> T parseObject(String text, Class<T> clazz) {
        return JSON.parseObject(text, clazz, JSONReader.Feature.SupportSmartMatch);
    }
	
}
