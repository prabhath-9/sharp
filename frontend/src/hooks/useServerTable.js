import { useState } from 'react';
import { useDebounce } from './useDebounce';

/** Centralises page / size / sort / search state for a server-driven table. */
export function useServerTable({ defaultSort = 'id', defaultDir = 'asc', defaultSize = 10 } = {}) {
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(defaultSize);
  const [sortField, setSortField] = useState(defaultSort);
  const [sortDir, setSortDir] = useState(defaultDir);
  const [search, setSearch] = useState('');
  const [filters, setFilters] = useState({});
  const debouncedSearch = useDebounce(search, 400);

  const onSort = (field, dir) => {
    setSortField(field);
    setSortDir(dir);
    setPage(0);
  };
  const onSearchChange = (value) => {
    setSearch(value);
    setPage(0);
  };
  const onPageSizeChange = (size) => {
    setPageSize(size);
    setPage(0);
  };
  const setFilter = (key, value) => {
    setFilters((f) => ({ ...f, [key]: value === '' ? undefined : value }));
    setPage(0);
  };

  const params = {
    page,
    size: pageSize,
    sort: `${sortField},${sortDir}`,
    search: debouncedSearch || undefined,
    ...filters,
  };

  return {
    page, setPage, pageSize, onPageSizeChange,
    sortField, sortDir, onSort,
    search, onSearchChange,
    filters, setFilter,
    params,
  };
}
