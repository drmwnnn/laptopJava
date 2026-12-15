import { Route, Routes } from 'react-router-dom';
import Layout from './components/layout/Layout';
import BenchmarkPage from './pages/BenchmarkPage';
import SearchPage from './pages/SearchPage';

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<SearchPage />} />
        <Route path="pengujian" element={<BenchmarkPage />} />
      </Route>
    </Routes>
  );
}
