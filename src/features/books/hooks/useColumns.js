import { useEffect, useState } from 'react';

function getColumns() {
  if (typeof window === 'undefined') return 4;
  if (window.matchMedia('(max-width: 599px)').matches) return 2;
  if (window.matchMedia('(max-width: 1023px)').matches) return 3;
  return 4;
}

// 화면 너비에 따른 선반 열 수 (4 / 3 / 2)
export default function useColumns() {
  const [columns, setColumns] = useState(getColumns);

  useEffect(() => {
    const queries = [
      window.matchMedia('(max-width: 599px)'),
      window.matchMedia('(max-width: 1023px)'),
    ];
    const update = () => setColumns(getColumns());

    queries.forEach((query) => query.addEventListener('change', update));
    update();

    return () => {
      queries.forEach((query) => query.removeEventListener('change', update));
    };
  }, []);

  return columns;
}
