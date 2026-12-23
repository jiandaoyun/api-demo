/**
 * Copyright (c) 2015-2026, FineX, All Rights Reserved.
 */

package model

// ExternalMember 外部用户
type ExternalMember struct {
	Username string `json:"username"`
	Name     string `json:"name"`
	Roles    []int  `json:"roles"`
	Type     int    `json:"type"`
	Status   int    `json:"status"`
}

// ExternalMemberResponse 外部用户返回
type ExternalMemberResponse struct {
	User ExternalMember `json:"user"`
}
