package com.reinsurance.utils;

import java.util.ArrayList;
import java.util.List;

import com.github.pagehelper.Page;
import org.springframework.beans.BeanUtils;

public class ReinsuObjectUtil {

	/**
     * 将list对象copy成另一个list
     *
     * @param sourceList
     * @param targetTypeClass
     * @param <T>
     * @return
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
	public static <T> List<T> convertList(List<?> sourceList, Class<T> targetTypeClass) {
        if (null == targetTypeClass) {
            return null;
        }
        if (null == sourceList || sourceList.size() == 0) {
            //此处返回一个空的list ，list 类型为targetTypeClass
            return new ArrayList<>();
        }
        
        if (sourceList instanceof Page) {

            Page<T> page = new Page();
            BeanUtils.copyProperties(sourceList, page);
            page.addAll(ReinsuJsonUtil.parseArray(ReinsuJsonUtil.toJsonString(sourceList), targetTypeClass));
            return page;
        } else {
            return ReinsuJsonUtil.parseArray(ReinsuJsonUtil.toJsonString(sourceList), targetTypeClass);
        }
    }
    
    /**
     * 将一个对象转换成另一个对象
     *
     * @param sourceModel     源对象
     * @param targetTypeClass 目标对象的类
     * @param <T>             目标对象的类型
     * @return 目标对象
     */
    public static <T> T convertModel(Object sourceModel, Class<T> targetTypeClass) {
        if (null == sourceModel) {
            return null;
        }
        if (null == targetTypeClass) {
            return null;
        }
        // 使用 JSON 工具将源对象转换为 JSON 字符串，然后再解析成目标类型的对象
        return ReinsuJsonUtil.parseObject(ReinsuJsonUtil.toJsonString(sourceModel), targetTypeClass);
    }
}
