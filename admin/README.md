# Games Central Admin

Run these commands from the admin directory.

```powershell
npm.cmd ci
npm.cmd run dev
```

Open http://localhost:5173/admin/.

Run `npm.cmd run lint` to lint the source and `npm.cmd run build` to type-check and build it.

Deploy the contents of `dist/` under `/admin/`. Configure the host to serve
`/admin/index.html` for client-side routes under `/admin/`.

## Reusable components

`DataTable` searches the supplied rows across columns with a `searchValue`
function. Use Ant Design's `sorter` on each sortable column. Search, sort,
and pagination run in the browser over the rows passed to the component.

```tsx
<DataTable
  rowKey="id"
  rows={games}
  columns={[
    {
      title: 'Title',
      dataIndex: 'title',
      searchValue: (game) => game.title,
      sorter: (left, right) => left.title.localeCompare(right.title),
    },
  ]}
/>
```

`ShamsiDatePicker` displays Persian dates and digits. Its controlled value
uses a Gregorian `YYYY-MM-DD` string, ready to include in a JSON request.
Clearing the picker emits `null`.

```tsx
const [releaseDate, setReleaseDate] = useState<string | null>(null)

<ShamsiDatePicker value={releaseDate} onChange={setReleaseDate} />
// Request body: JSON.stringify({ releaseDate })
```
