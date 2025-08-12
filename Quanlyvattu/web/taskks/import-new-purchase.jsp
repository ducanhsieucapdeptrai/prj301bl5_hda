<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <title>Import New Purchase Requests</title>
        <link href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css" rel="stylesheet">
    </head>
    <body class="bg-gray-100 p-6">
        <div class="max-w-6xl mx-auto">
            <h1 class="text-2xl font-bold mb-4">Import New Purchase Requests</h1>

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
                    <c:forEach var="r" items="${importNewPurchaseList}" varStatus="loop">
                        <tr class="hover:bg-gray-100">
                            <td class="border px-4 py-2">${loop.index + 1}</td>
                            <td class="border px-4 py-2">${r.requestedByName}</td>
                            <td class="border px-4 py-2">${r.requestDate}</td>
                            <td class="border px-4 py-2">${r.note}</td>
                            <td class="border px-4 py-2">${r.statusDescription}</td>
                            <td class="border px-4 py-2">
                                <a href="warehousereport?requestId=${r.requestId}"
                                   class="text-blue-600 hover:underline">
                                    Detail
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </body>
</html>
