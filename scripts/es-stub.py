#!/usr/bin/env python3
"""极简 ES HTTP 占位服务（仅用于最小栈 A，不启动 Elasticsearch）。

seckill 启动时 Spring Data ES 的 GoodsRepository 会探测索引是否存在，
本服务仅返回 200，让应用完成初始化；ES 搜索类接口不可用。
"""
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json

INFO = {
    "name": "es-stub",
    "cluster_name": "goodskill-stub",
    "version": {
        "number": "9.2.2",
        "build_flavor": "default",
        "build_type": "tar",
        "build_hash": "stub",
        "build_date": "2026-01-01T00:00:00.000Z",
        "build_snapshot": False,
        "lucene_version": "10.0.0",
        "minimum_wire_compatibility_version": "8.0.0",
        "minimum_index_compatibility_version": "8.0.0",
    },
    "tagline": "You Know, for Search",
}


class Handler(BaseHTTPRequestHandler):
    def _reply(self, body):
        data = json.dumps(body).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("X-Elastic-Product", "Elasticsearch")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        if self.command != "HEAD":
            self.wfile.write(data)

    def do_HEAD(self):
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("X-Elastic-Product", "Elasticsearch")
        self.end_headers()

    def do_GET(self):
        self._reply(INFO if self.path in ("/", "") else {"hits": {"total": {"value": 0}, "hits": []}})

    def do_POST(self):
        self._reply({"acknowledged": True, "result": "created"})

    def do_PUT(self):
        self._reply({"acknowledged": True, "result": "created"})

    def do_DELETE(self):
        self._reply({"acknowledged": True, "result": "deleted"})

    def log_message(self, fmt, *args):
        return


if __name__ == "__main__":
    ThreadingHTTPServer(("127.0.0.1", 9200), Handler).serve_forever()
