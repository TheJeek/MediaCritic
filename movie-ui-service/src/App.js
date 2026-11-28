"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
const react_router_dom_1 = require("react-router-dom");
const HomePage_tsx_1 = require("./pages/HomePage/HomePage.tsx");
function App() {
    return (<react_router_dom_1.BrowserRouter basename="/mediacritic">
            <react_router_dom_1.Routes>
                <react_router_dom_1.Route path="/" element={<HomePage_tsx_1.default />}/>
                <react_router_dom_1.Route path="*" element={<HomePage_tsx_1.default />}/>
            </react_router_dom_1.Routes>
        </react_router_dom_1.BrowserRouter>);
}
exports.default = App;
