from http import HTTPStatus
import json


class APIError(Exception):
    def __init__(self, status_code, code, message):
        super().__init__(message)
        self.status_code = status_code
        self.code = code
        self.message = message


def _default_status_message(status_code, reason=''):
    if isinstance(reason, str) and reason.strip():
        return reason.strip()
    try:
        return HTTPStatus(status_code).phrase
    except ValueError:
        return ''


def create_api_error(status_code, body=None, reason=''):
    parsed = None
    if isinstance(body, dict):
        parsed = body
    elif isinstance(body, (str, bytes)) and body:
        try:
            text = body.decode('utf-8', errors='replace') if isinstance(body, bytes) else body
            if text.strip():
                parsed = json.loads(text)
        except (ValueError, TypeError):
            parsed = None

    code = 0
    message = ''
    if isinstance(parsed, dict):
        raw_code = parsed.get('code')
        if isinstance(raw_code, int) and not isinstance(raw_code, bool):
            code = raw_code
        raw_msg = parsed.get('msg')
        if isinstance(raw_msg, str):
            message = raw_msg.strip()

    if not message:
        message = _default_status_message(status_code, reason)

    return APIError(status_code, code, message)
