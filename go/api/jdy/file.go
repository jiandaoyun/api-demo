/**
 * Copyright (c) 2015-2022, FineX, All Rights Reserved.
 * @author Thomas.Zhuang
 * @date 2022/5/17
 */

package jdy

import (
	"bytes"
	"encoding/json"
	"fmt"
	"io"
	"mime/multipart"
	"net/http"
	"os"

	"github.com/jiandaoyun/api-demo/go/base"
	"github.com/jiandaoyun/api-demo/go/model"
)

// FileApiClient 文件Api
type FileApiClient struct {
	*base.ApiClient
}

func (api *FileApiClient) ValidVersion(version string) bool {
	return map[string]bool{
		"v1": true,
		"v5": true,
	}[version]
}

func (api *FileApiClient) DefaultVersion() string {
	return "v5"
}

func (api *FileApiClient) checkVersion() {
	if !api.ValidVersion(api.Version) {
		api.Version = api.DefaultVersion()
	}
}

// DoRequest 发送http请求
func (api *FileApiClient) DoRequest(option *base.RequestOption) (responseBody []byte, err error) {
	api.checkVersion()
	return api.ApiClient.DoRequest(option)
}

// UploadToken 获取文件上传凭证和上传地址接口
func (api *FileApiClient) UploadToken(appId, entryId, transactionId string) (responseBody *model.TokenAndURLList, err error) {
	var path string
	var payload []byte

	api.checkVersion()
	switch api.Version {
	case "v1":
		path = fmt.Sprintf("app/%s/entry/%s/file/get_upload_token", appId, entryId)
		payload, err = json.Marshal(map[string]interface{}{
			"transaction_id": transactionId,
		})
		if err != nil {
			return
		}
	case "v5":
		path = "app/entry/file/get_upload_token"
		// 参数app_id和entry_id放入body
		payload, err = json.Marshal(map[string]interface{}{
			"transaction_id": transactionId,
			"app_id":         appId,
			"entry_id":       entryId,
		})
		if err != nil {
			return
		}
	}

	response, err := api.DoRequest(&base.RequestOption{
		Method:  "POST",
		Path:    path,
		Payload: payload,
	})
	if err != nil {
		return
	}

	err = json.Unmarshal(response, &responseBody)
	return
}

// UploadFile 文件上传接口
func (api *FileApiClient) UploadFile(url, token string, file *os.File) (responseBody *model.FileKey, err error) {
	body := new(bytes.Buffer)
	writer := multipart.NewWriter(body)

	writer.WriteField("token", token)
	w, err := writer.CreateFormFile("file", file.Name())
	if err != nil {
		return
	}
	_, err = io.Copy(w, file)
	if err != nil {
		return
	}
	writer.Close()

	req, err := http.NewRequest(http.MethodPost, url, body)
	if err != nil {
		return
	}
	req.Header.Set("Content-Type", writer.FormDataContentType())

	response, err := http.DefaultClient.Do(req)
	if err != nil {
		return
	}
	defer response.Body.Close()

	r, err := io.ReadAll(response.Body)
	if err != nil {
		return
	}

	if response.StatusCode != http.StatusOK {
		err = base.NewAPIError(response.StatusCode, r)
		return
	}

	err = json.Unmarshal(r, &responseBody)
	return
}
