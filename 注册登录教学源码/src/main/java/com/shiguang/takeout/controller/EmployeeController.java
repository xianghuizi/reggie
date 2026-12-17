package com.shiguang.takeout.controller;

import com.shiguang.takeout.common.Result;
import com.shiguang.takeout.entity.Employee;
import com.shiguang.takeout.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端账号创建接口
 *
 * 这就是管理端的「注册」入口：由已登录的管理员在后台新增一个员工账号。
 * 和用户端的自助注册不同 —— 管理端不允许自己注册自己，
 * 只能由已有管理员开通，这是权限上的基本要求。
 *
 * 这个接口需要令牌（不在 excludePathPatterns 里），
 * 所以它也顺带演示了「带令牌才能调用受保护接口」。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 新增员工账号
     *
     * 请求体示例：
     * {
     *   "username": "wangwu",
     *   "password": "123456",
     *   "name": "王五",
     *   "phone": "13800000002",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /**
     * 根据 id 获取员工信息
     *
     * 路径上的 {id} 由 @PathVariable 取出来传给 Service；
     * Service 查到后会把密码哈希置空，避免跟着响应泄露。
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        return Result.success(employeeService.getById(id));
    }

    /**
     * 带可选条件的员工列表
     *
     * 两个参数都是 required = false，不传或传空串都当作「不过滤」：
     *   GET /admin/employees                       → 全部
     *   GET /admin/employees?name=王                → 姓名含「王」
     *   GET /admin/employees?status=0              → 只看禁用的
     *   GET /admin/employees?name=王&status=1      → 两个条件同时满足
     *
     * 注意这里是 /employees（复数），和上面的 /employee/{id}（单数）不是同一个路径，
     * Spring 不会把 "employees" 当成 id 去匹配，两者互不影响。
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(@RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(name, status));
    }

    /**
     * 批量停用账号
     *
     * 请求体直接是 id 数组，例如：[2, 3]。
     * Service 先拦空集合，再由一条 update ... where id in (...) 完成批量停用。
     */
    @PutMapping("/employees/disable")
    public Result<Integer> disable(@RequestBody List<Long> ids) {
        int count = employeeService.disableByIds(ids);
        return Result.success("已停用 " + count + " 个账号", count);
    }
}
