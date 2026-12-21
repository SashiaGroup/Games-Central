import { Button, Layout, Result, Typography } from 'antd'
import { Link, Route, Routes } from 'react-router'

export default function App() {
  return (
    <Layout style={{ minHeight: '100dvh' }}>
      <Layout.Header style={{ display: 'flex', alignItems: 'center' }}>
        <Link to="/" style={{ color: '#fff', fontSize: 18, fontWeight: 600 }}>
          Games Central Admin
        </Link>
      </Layout.Header>
      <Layout.Content style={{ padding: 'clamp(20px, 5vw, 48px)' }}>
        <Routes>
          <Route path="/" element={<Typography.Title>Dashboard</Typography.Title>} />
          <Route
            path="*"
            element={
              <Result
                status="404"
                title="Page not found"
                extra={<Button type="primary" href={import.meta.env.BASE_URL}>Back to dashboard</Button>}
              />
            }
          />
        </Routes>
      </Layout.Content>
    </Layout>
  )
}
