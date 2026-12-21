import { Input, Table } from 'antd'
import type { TableColumnsType, TableProps } from 'antd'
import { useState } from 'react'

type DataColumn<Row> = TableColumnsType<Row>[number] & {
  searchValue?: (row: Row) => string | number | null | undefined
}

type DataTableProps<Row extends object> = Pick<TableProps<Row>, 'rowKey' | 'loading'> & {
  rows: readonly Row[]
  columns: DataColumn<Row>[]
  searchLabel?: string
}

export function DataTable<Row extends object>({
  rows,
  columns,
  rowKey,
  loading,
  searchLabel = 'Search table',
}: DataTableProps<Row>) {
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(10)
  const searchable = columns.filter((column) => column.searchValue)
  const term = query.trim().toLocaleLowerCase()
  const filtered = term && searchable.length
    ? rows.filter((row) => searchable.some((column) =>
        String(column.searchValue?.(row) ?? '').toLocaleLowerCase().includes(term),
      ))
    : rows

  return (
    <>
      {searchable.length > 0 && (
        <Input.Search
          aria-label={searchLabel}
          placeholder={searchLabel}
          allowClear
          value={query}
          style={{ maxWidth: 320, marginBottom: 16 }}
          onChange={(event) => {
            setQuery(event.target.value)
            setPage(1)
          }}
        />
      )}
      <Table<Row>
        rowKey={rowKey}
        loading={loading}
        columns={columns}
        dataSource={filtered}
        scroll={{ x: 'max-content' }}
        pagination={{
          current: Math.min(page, Math.max(1, Math.ceil(filtered.length / pageSize))),
          pageSize,
          showSizeChanger: true,
          onChange: (nextPage, nextSize) => {
            setPage(nextSize === pageSize ? nextPage : 1)
            setPageSize(nextSize)
          },
        }}
        onChange={(_pagination, _filters, _sorter, { action }) => {
          if (action === 'sort' || action === 'filter') setPage(1)
        }}
      />
    </>
  )
}
