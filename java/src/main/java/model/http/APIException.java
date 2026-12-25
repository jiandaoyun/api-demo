package model.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.impl.EnglishReasonPhraseCatalog;

import java.util.Locale;
import java.util.Map;

/**
 * 服务端返回的结构化错误
 */
public class APIException extends RuntimeException {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final int statusCode;
    private final int code;

    public APIException(int statusCode, int code, String message) {
        super(message);
        this.statusCode = statusCode;
        this.code = code;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public int getCode() {
        return code;
    }

    /**
     * 从 HTTP 状态码和响应体构造 APIException
     *
     * @param statusCode   - HTTP 状态码
     * @param body         - 响应正文
     * @param reasonPhrase - HTTP 状态说明
     * @return APIException 实例
     */
    public static APIException fromResponse(int statusCode, String body, String reasonPhrase) {
        int code = 0;
        String message = "";

        if (StringUtils.isNotBlank(body)) {
            try {
                Map<String, Object> parsed = OBJECT_MAPPER.readValue(body, new TypeReference<Map<String, Object>>() {
                });
                if (parsed != null) {
                    Object rawCode = parsed.get("code");
                    if (rawCode instanceof Integer || rawCode instanceof Long
                            || rawCode instanceof Short || rawCode instanceof Byte) {
                        code = ((Number) rawCode).intValue();
                    }
                    Object rawMsg = parsed.get("msg");
                    if (rawMsg instanceof String) {
                        message = ((String) rawMsg).trim();
                    }
                }
            } catch (Exception ignored) {
                code = 0;
                message = "";
            }
        }

        if (StringUtils.isBlank(message)) {
            if (StringUtils.isNotBlank(reasonPhrase)) {
                message = reasonPhrase.trim();
            } else {
                try {
                    String defaultReason = EnglishReasonPhraseCatalog.INSTANCE.getReason(statusCode, Locale.ENGLISH);
                    message = defaultReason != null ? defaultReason : "";
                } catch (IllegalArgumentException ignored) {
                    message = "";
                }
            }
        }

        return new APIException(statusCode, code, message);
    }
}
