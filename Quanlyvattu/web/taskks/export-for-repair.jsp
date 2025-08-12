<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Export for Repair Requests</title>
        <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
        <style>
            .expandable-row {
                display: none;
            }
        </style>
    </head>
    <body class="bg-gray-100 p-6">
        <div class="max-w-6xl mx-auto">
            <h1 class="text-2xl font-bold mb-4">Export for Repair Requests</h1>

            <table class="w-full bg-white shadow-md table-auto border-collapse">
                <thead class="bg-blue-100">
                    <tr>
                        <th class="border px-4 py-2">#</th>
                        <th class="border px-4 py-2">Requested By</th>
                        <th class="border px-4 py-2">Date</th>
                        <th class="border px-4 py-2">Note</th>
                        <th class="border px-4 py-2">Status</th>
                        <th class="border px-4 py-2">Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="r" items="${exportRepairList}" varStatus="loop">
                        <!-- MAIN ROW -->
                        <tr class="hover:bg-gray-100 cursor-pointer" onclick="toggleRow(${loop.index})">
                            <td class="border px-4 py-2">${loop.index + 1}</td>
                            <td class="border px-4 py-2">${r.requestedByName}</td>
                            <td class="border px-4 py-2">${r.requestDate}</td>
                            <td class="border px-4 py-2">${r.note}</td>
                            <td class="border px-4 py-2">${r.statusDescription}</td>
                            <td class="border px-4 py-2">
                                <a href="warehousereport?requestId=${r.requestId}" class="text-blue-600 hover:underline">Detail</a>
                            </td>
                        </tr>

                        <!-- EXPANDABLE DETAIL ROW -->
                        <tr class="expandable-row" id="expandRow-${loop.index}">
                            <td colspan="6" class="bg-gray-50 border px-4 py-2">
                                <c:choose>
                                    <c:when test="${not empty r.convertedImportRequest}">
                                        <h2 class="font-semibold text-green-700 mb-2">Linked Import from Repair:</h2>
                                        <table class="w-full table-auto border text-sm">
                                            <thead class="bg-green-100">
                                                <tr>
                                                    <th class="border px-4 py-2">Requested By</th>
                                                    <th class="border px-4 py-2">Date</th>
                                                    <th class="border px-4 py-2">Note</th>
                                                    <th class="border px-4 py-2">Status</th>
                                                    <th class="border px-4 py-2">Action</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <tr>
                                                    <td class="border px-4 py-2">${r.convertedImportRequest.requestedByName}</td>
                                                    <td class="border px-4 py-2">${r.convertedImportRequest.requestDate}</td>
                                                    <td class="border px-4 py-2">${r.convertedImportRequest.note}</td>
                                                    <td class="border px-4 py-2">${r.convertedImportRequest.statusDescription}</td>
                                                    <td class="border px-4 py-2">
                                                        <a href="warehousereport?requestId=${r.convertedImportRequest.requestId}"
                                                           class="text-blue-600 hover:underline">
                                                            Detail
                                                        </a>
                                                    </td>
                                                </tr>
                                            </tbody>
                                        </table>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-gray-500 text-center py-4">No linked import request to display.</p>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>

                    </c:forEach>
                </tbody>
            </table>
        </div>

        <script>
            function toggleRow(index) {
                const row = document.getElementById("expandRow-" + index);
                row.style.display = row.style.display === "table-row" ? "none" : "table-row";
            }
        </script>
    </body>
</html>  