import {
  Card, Table, TableHead, TableBody, TableRow, TableCell, TableContainer,
  TableSortLabel, TablePagination, Skeleton, Box, Typography,
} from '@mui/material';
import InboxRoundedIcon from '@mui/icons-material/InboxRounded';

/**
 * Server-driven table. The parent owns page/size/sort/search state and supplies rows.
 * columns: [{ field, headerName, sortable?, align?, width?, render?(row) }]
 */
export default function DataTable({
  columns,
  rows = [],
  loading = false,
  page = 0,
  pageSize = 10,
  total = 0,
  onPageChange,
  onPageSizeChange,
  sortField,
  sortDir = 'asc',
  onSort,
  onRowClick,
  emptyText = 'No records found',
}) {
  const colSpan = columns.length;

  const handleSort = (field) => {
    if (!onSort) return;
    const isActive = sortField === field;
    onSort(field, isActive && sortDir === 'asc' ? 'desc' : 'asc');
  };

  return (
    <Card>
      <TableContainer sx={{ overflowX: 'auto' }}>
        <Table>
          <TableHead>
            <TableRow>
              {columns.map((col) => (
                <TableCell
                  key={col.field}
                  align={col.align}
                  sx={{ fontWeight: 700, whiteSpace: 'nowrap', width: col.width }}
                  sortDirection={sortField === col.field ? sortDir : false}
                >
                  {col.sortable === false ? (
                    col.headerName
                  ) : (
                    <TableSortLabel
                      active={sortField === col.field}
                      direction={sortField === col.field ? sortDir : 'asc'}
                      onClick={() => handleSort(col.field)}
                    >
                      {col.headerName}
                    </TableSortLabel>
                  )}
                </TableCell>
              ))}
            </TableRow>
          </TableHead>

          <TableBody>
            {loading &&
              Array.from({ length: pageSize }).map((_, i) => (
                <TableRow key={`sk-${i}`}>
                  {columns.map((col) => (
                    <TableCell key={col.field}>
                      <Skeleton variant="text" width="80%" />
                    </TableCell>
                  ))}
                </TableRow>
              ))}

            {!loading && rows.length === 0 && (
              <TableRow>
                <TableCell colSpan={colSpan} sx={{ border: 0 }}>
                  <Box sx={{ py: 6, textAlign: 'center', color: 'text.secondary' }}>
                    <InboxRoundedIcon sx={{ fontSize: 44, opacity: 0.4 }} />
                    <Typography sx={{ mt: 1 }}>{emptyText}</Typography>
                  </Box>
                </TableCell>
              </TableRow>
            )}

            {!loading &&
              rows.map((row) => (
                <TableRow
                  key={row.id}
                  hover
                  onClick={onRowClick ? () => onRowClick(row) : undefined}
                  sx={{ cursor: onRowClick ? 'pointer' : 'default' }}
                >
                  {columns.map((col) => (
                    <TableCell key={col.field} align={col.align} sx={{ whiteSpace: 'nowrap' }}>
                      {col.render ? col.render(row) : row[col.field]}
                    </TableCell>
                  ))}
                </TableRow>
              ))}
          </TableBody>
        </Table>
      </TableContainer>

      <TablePagination
        component="div"
        count={total}
        page={page}
        rowsPerPage={pageSize}
        onPageChange={(_e, newPage) => onPageChange?.(newPage)}
        onRowsPerPageChange={(e) => onPageSizeChange?.(parseInt(e.target.value, 10))}
        rowsPerPageOptions={[5, 10, 25, 50]}
      />
    </Card>
  );
}
