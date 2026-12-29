/**
* Copyright (c) 2015-2022, FineX, All Rights Reserved.
* @author Thomas.Zhuang
* @date 2022/06/13
 */

package model

// Member 成员
type Member struct {
	Id          string                 `json:"_id,omitempty"`
	Username    string                 `json:"username"`
	Name        string                 `json:"name"`
	Type        int                    `json:"type,omitempty"`
	Status      int                    `json:"status,omitempty"`
	Departments []int                  `json:"departments"`
	IntegrateId string                 `json:"integrate_id,omitempty"`
	Ext         map[string]interface{} `json:"ext,omitempty"`
}

// MemberList 成员列表
type MemberList struct {
	Users []Member `json:"users"`
}

// MemberResponse 成员返回
type MemberResponse struct {
	User Member `json:"user"`
}

// UserFieldOption 成员自定义字段选项
type UserFieldOption struct {
	Text     string `json:"text"`
	Value    string `json:"value"`
	Selected *bool  `json:"selected,omitempty"`
}

// UserField 成员自定义字段
type UserField struct {
	WidgetName string            `json:"widget_name"`
	Name       string            `json:"name"`
	Type       string            `json:"type"`
	Source     string            `json:"source"`
	NoRepeat   *bool             `json:"no_repeat,omitempty"`
	Items      []UserFieldOption `json:"items,omitempty"`
}

// UserFieldList 成员自定义字段列表
type UserFieldList struct {
	Fields []UserField `json:"fields"`
}
