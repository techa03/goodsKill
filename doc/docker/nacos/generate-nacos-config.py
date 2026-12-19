#!/usr/bin/env python3
"""根据仓库根目录的公共 YAML 重新生成 Nacos 初始化 SQL。

唯一配置源：
  - goodskill-common-connection.yml
  - goodskill-common.yml

脚本会更新 goodskill-web/src/main/sql/nacos_config.sql 中带标记的区块，
并清理不参与初始化、容易误导的 his_config_info 历史数据。
"""

from __future__ import annotations

import hashlib
import re
import sys
from pathlib import Path

BEGIN_MARKER = "-- >>> BEGIN GENERATED NACOS COMMON CONFIG"
END_MARKER = "-- <<< END GENERATED NACOS COMMON CONFIG"

CONFIG_FILES = ("goodskill-common-connection.yml", "goodskill-common.yml")
GROUP_ID = "DEFAULT_GROUP"


def sql_literal(value: str) -> str:
    """按 MySQL 默认转义规则输出字符串字面量。"""
    return "'" + value.replace("\\", "\\\\").replace("'", "''") + "'"


def build_block(repo_root: Path) -> str:
    rows = []
    for file_name in CONFIG_FILES:
        path = repo_root / file_name
        content = path.read_text(encoding="utf-8")
        if not content.endswith("\n"):
            content += "\n"
        md5 = hashlib.md5(content.encode("utf-8")).hexdigest()
        rows.append(
            "("
            f"{sql_literal(file_name)},{sql_literal(GROUP_ID)},"
            f"{sql_literal(content)},{sql_literal(md5)},"
            "NOW(),NOW(),NULL,NULL,'','',NULL,NULL,NULL,'yaml',NULL)"
        )

    return "\n".join(
        [
            BEGIN_MARKER,
            "-- 由 doc/docker/nacos/generate-nacos-config.py 生成，请勿手工修改本区块。",
            "-- 唯一配置源：仓库根目录 goodskill-common-connection.yml、goodskill-common.yml。",
            "INSERT INTO `config_info`",
            "(`data_id`,`group_id`,`content`,`md5`,`gmt_create`,`gmt_modified`,`src_user`,`src_ip`,"
            "`app_name`,`tenant_id`,`c_desc`,`c_use`,`effect`,`type`,`c_schema`)",
            "VALUES",
            ",\n".join(rows),
            "ON DUPLICATE KEY UPDATE `content`=VALUES(`content`),`md5`=VALUES(`md5`),`gmt_modified`=NOW();",
            END_MARKER,
        ]
    )


def main() -> int:
    repo_root = Path(__file__).resolve().parents[3]
    sql_path = repo_root / "goodskill-web" / "src" / "main" / "sql" / "nacos_config.sql"
    sql = sql_path.read_text(encoding="utf-8")
    block = build_block(repo_root)

    if BEGIN_MARKER in sql and END_MARKER in sql:
        sql = re.sub(
            re.escape(BEGIN_MARKER) + r".*?" + re.escape(END_MARKER),
            block,
            sql,
            flags=re.S,
        )
    else:
        anchor = "--\n-- Table structure for table `config_info_aggr`"
        if anchor not in sql:
            print("未找到 config_info_aggr 锚点，无法写入生成区块", file=sys.stderr)
            return 1
        sql = sql.replace(anchor, block + "\n\n" + anchor, 1)

    # 历史配置不参与 Nacos 启动初始化，清理掉旧的 data-id，避免出现 goodskill-service-provider.yml 等过期标识
    sql = re.sub(
        r"(?m)^INSERT INTO `his_config_info` VALUES .*$",
        "-- 历史配置已清理：初始化只保留 config_info 中的有效配置",
        sql,
    )

    sql_path.write_text(sql, encoding="utf-8")
    print(f"已更新 {sql_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
