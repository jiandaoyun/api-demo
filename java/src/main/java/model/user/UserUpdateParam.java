package model.user;

import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;

public class UserUpdateParam {

    private String name;

    private String userName;

    /**
     * 非必填
     */
    private List<Long> departmentList;

    /**
     * 非必填，成员自定义字段（v6）
     */
    private Map<String, Object> ext;

    public UserUpdateParam() {
    }

    public UserUpdateParam(String name, String userName) {
        this.name = name;
        this.userName = userName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public List<Long> getDepartmentList() {
        return departmentList;
    }

    public void setDepartmentList(List<Long> departmentList) {
        this.departmentList = departmentList;
    }

    public Map<String, Object> getExt() {
        return ext;
    }

    public void setExt(Map<String, Object> ext) {
        this.ext = ext;
    }

    public boolean isValid() {
        return StringUtils.isNotBlank(this.getUserName());
    }

    @Override
    public String toString() {
        return "UserUpdateParam{" +
                "name='" + name + '\'' +
                ", userName='" + userName + '\'' +
                ", departmentList=" + departmentList +
                ", ext=" + ext +
                '}';
    }
}
