/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package model

// CorpCoopDeptList 企业互联部门列表
type CorpCoopDeptList struct {
	DeptList []Dept `json:"dept_list"`
}

// CorpCoopMemberList 企业互联对接人列表
type CorpCoopMemberList struct {
	MemberList []Member `json:"member_list"`
}

// CorpCoopMemberResponse 企业互联对接人详情响应
type CorpCoopMemberResponse struct {
	Member Member `json:"member"`
}
