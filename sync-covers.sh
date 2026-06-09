#!/bin/bash
# 用法: ./sync-covers.sh
# 把海报放到 static/uploads/selffind/，然后跑这个脚本即可同步到 target

SRC="src/main/resources/static/uploads/selffind"
DST="target/classes/static/uploads/selffind"

mkdir -p "$DST"
cp "$SRC"/*.jpg "$DST"/ 2>/dev/null
echo "✅ 海报已同步到 target/"
echo ""
echo "📋 当前 selffind 目录下的海报："
ls -lh "$SRC"/ | awk 'NR>1 {printf "  %-30s %s\n", $9, $5}'
echo ""
echo "💡 更新数据库示例："
echo "  mysql -u root -pkali movieus -e \"UPDATE movie SET cover_url = '/uploads/selffind/xxx.jpg' WHERE id = N;\""
