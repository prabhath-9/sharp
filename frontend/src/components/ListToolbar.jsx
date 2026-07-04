import { Box, TextField, InputAdornment, Button, Stack } from '@mui/material';
import SearchRoundedIcon from '@mui/icons-material/SearchRounded';
import AddRoundedIcon from '@mui/icons-material/AddRounded';

export default function ListToolbar({
  searchValue, onSearch, searchPlaceholder = 'Search…',
  children, onNew, newLabel = 'New', canCreate = true,
}) {
  const showSearch = typeof onSearch === 'function';

  return (
    <Box
      sx={{
        display: 'flex',
        gap: 1.5,
        flexWrap: 'wrap',
        alignItems: 'center',
        mb: 2,
      }}
    >
      {showSearch && (
        <TextField
          size="small"
          value={searchValue}
          onChange={(e) => onSearch(e.target.value)}
          placeholder={searchPlaceholder}
          sx={{ minWidth: 260, flex: '1 1 260px', maxWidth: 380 }}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchRoundedIcon fontSize="small" />
              </InputAdornment>
            ),
          }}
        />
      )}
      <Stack direction="row" spacing={1.5} sx={{ flexWrap: 'wrap' }}>
        {children}
      </Stack>
      <Box sx={{ flex: 1 }} />
      {canCreate && onNew && (
        <Button variant="contained" startIcon={<AddRoundedIcon />} onClick={onNew}>
          {newLabel}
        </Button>
      )}
    </Box>
  );
}
