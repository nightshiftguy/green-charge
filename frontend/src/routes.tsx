import App from "./pages/App.tsx";
import ErrorPage from "./pages/ErrorPage.tsx";
import HomePage from "./pages/HomePage.tsx";
import LoginPage from "./pages/LoginPage.tsx";
import BestChargingWindow from "./pages/BestChargingWindow.tsx";
import MyReservationsPage from "./pages/MyReservationsPage.tsx";
import RequireAuth from "./components/RequreAuth.tsx";
import ChargerDetailsPage from "./pages/ChargerDetailsPage.tsx";
import ChargersPage from "./pages/ChargersPage.tsx";

const routes = [
    {
        path: '/',
        element: <App/>,
        errorElement: <ErrorPage/>,
        children: [
            {
                index: true,
                element: <HomePage/>
            },
            {
                path: 'login',
                element: <LoginPage/>
            },
            { path: 'charging-window', element: <BestChargingWindow/> },
            { path: 'chargers', element: <ChargersPage/> },
            { path: 'chargers/:publicId', element: <ChargerDetailsPage/> },
            { element: <RequireAuth/>, children: [
                { path: 'my-reservations', element: <MyReservationsPage/> },
                ]},
        ]
    }
]

export default routes;