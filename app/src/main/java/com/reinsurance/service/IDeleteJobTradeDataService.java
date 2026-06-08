package com.reinsurance.service;


public interface IDeleteJobTradeDataService {
	
	/**
	 * 删除某个批次的日志
	 * @param batchNo	批次号
	 * @return
	 */
	public int deleteCedeoutBatchLogByBatchNo(String secretKey, String batchNo);
	
	/**
	 * 删除某个批次的分出数据
	 * @param batchNo	批次号
	 * @return
	 */
	public int deleteDwsReinsuTradeByBatchNo(String secretKey, String batchNo);
	
	/**
	 * 删除某个批次的再保保单数据
	 * @param batchNo	批次号
	 * @return
	 */
	public int deleteDwsReinsuPolicyLiabilityByBatchNo(String secretKey, String batchNo);
}
