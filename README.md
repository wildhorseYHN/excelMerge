# Excel Diff Tool

Spring Boot 工具模块，用于 **Excel (xlsx) 对比与合并**，适用于生产环境的数据对账、配置比对、报表合并。

## 功能

- 按主键列（如 `id`）进行行匹配
- 逐列对比差异，支持忽略字段（如 `updateTime`、`remark`）
- 生成合并 Excel：
  - **Sheet1 合并结果**：保留 A 文件模板格式，仅更新变化单元格
  - **Sheet2 变更明细**：字段级 diff 日志
  - **Sheet3 统计信息**：新增/删除/修改行数与字段数
- 差异高亮：
  - 修改：黄色
  - 新增：绿色
  - 删除：红色

## 技术栈

- Spring Boot 2.7 + Java 8
- Apache POI 5.x（格式保留、公式、日期）
- EasyExcel（可选辅助，核心读写基于 POI）

## 模块结构

```
reader/     PoiStreamingExcelReader  - SAX 分批读取 + XSSF 公式读取
comparator/ ExcelComparator          - Map<id, RowData> 对比
            FieldCompareStrategy     - 策略模式，可扩展忽略规则
merger/     ExcelMerger              - 在模板 workbook 上应用 diff 标记
writer/     ExcelWriter              - 输出三 Sheet 结果文件
service/    ExcelDiffService         - 编排 read → compare → merge → write
```

## 快速开始

```bash
cd excel-diff-tool
mvn clean package
mvn spring-boot:run
```

### REST API

```bash
curl -X POST "http://localhost:8080/api/excel-diff/compare" \
  -F "fileA=@baseline.xlsx" \
  -F "fileB=@target.xlsx" \
  -F "primaryKeyColumn=id" \
  -F "ignoreFields=updateTime,remark" \
  -o merged-diff.xlsx
```

### Java 调用

```java
CompareConfig config = new CompareConfig();
config.setPrimaryKeyColumn("id");
config.addIgnoreField("updateTime");

ExcelDiffService service = ...;
service.compareAndWrite(Paths.get("a.xlsx"), Paths.get("b.xlsx"), Paths.get("out.xlsx"), config);
```

## 大文件说明（>= 5 万行）

- 读取：`PoiStreamingExcelReader` 支持 SAX 流式分批（`excel.diff.batch-size`，默认 1000）
- 对比：仅将 `Map<主键, RowData>` 保留在内存（轻量值对象，不含样式）
- 写入：基于 A 文件 `XSSFWorkbook` 复制模板后增量修改（POI 限制下，格式保留需加载 workbook）

> 生产建议：JVM 堆内存 >= 2GB；超大规模可考虑按 Sheet 分片对账。

## 配置

`application.yml`:

```yaml
excel:
  diff:
    batch-size: 1000
    default-ignore-fields:
      - updateTime
      - remark
```

## 扩展对比策略

实现 `FieldCompareStrategy` 接口，或在 `IgnoreFieldsCompareStrategy` 基础上装饰：

```java
public class CustomStrategy implements FieldCompareStrategy {
    @Override
    public boolean shouldCompare(String columnName, int columnIndex) { ... }

    @Override
    public boolean equals(CellData left, CellData right) { ... }
}
```

## 测试

```bash
mvn test
```
