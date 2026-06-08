export default {
  fieldList: [
    {
      id: "1",
      name: "系统参数",
      children: [
        {
          id: "11",
          type:'field',
          name: "岗位姓名",
          dataType: "string",
          dataTypeName: "字符串",
        },
        {
          id: "12",
          type:'field',
          name: "开始日期",
          dataType: "date",
          dataTypeName: "日期",
        },
        {
          id: "13",
          type:'field',
          name: "结束日期",
          dataType: "date",
          dataTypeName: "日期",
        },
        {
          id: "14",
          type:'field',
          name: "状态",
          dataType: "boolean",
          dataTypeName: "布尔",
        },
        {
          id: "15",
          type:'field',
          name: "序号",
          dataType: "number",
          dataTypeName: "数字",
        },
      ],
    },
    {
      id: "2",
      name: "入参",
      children: [
        {
          id: "21",
          type:'field',
          name: "岗位姓名",
          dataType: "string",
          dataTypeName: "字符串",
        },
        {
          id: "22",
          type:'field',
          name: "开始日期",
          dataType: "date",
          dataTypeName: "日期",
        },
        {
          id: "23",
          type:'field',
          name: "结束日期",
          dataType: "date",
          dataTypeName: "日期",
        },
        {
          id: "24",
          type:'field',
          name: "状态",
          dataType: "boolean",
          dataTypeName: "布尔",
        },
        {
          id: "25",
          type:'field',
          name: "序号",
          dataType: "number",
          dataTypeName: "数字",
        },
      ],
    },
  ],
  funcList: [
    {
      id: "1",
      name: "计算方法",
      children: [

        {
          id: "16",
          name: "+",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 加</li>
          </ul>
          `
        },
        {
          id: "17",
          name: "-",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 减</li>
          </ul>
          `
        },
        {
          id: "18",
          name: "*",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 乘以</li>
          </ul>
          `
        },
        {
          id: "19",
          name: "/",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 除以</li>
          </ul>
          `
        },
        {
          id: "20",
          name: "=",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 等于</li>
          </ul>
          `
        },
        {
          id: "21",
          name: ">",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 大于</li>
          </ul>
          `
        },
        {
          id: "22",
          name: "<",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 小于</li>
          </ul>
          `
        },
        {
          id: "23",
          name: ">=",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 大于等于</li>
          </ul>
          `
        },
        {
          id: "24",
          name: "<=",
          type: 'symbol',
          dataType: "date",
          dataTypeName: "运算符",
          desc: `
          <ul>
            <li class="info">运算符 小于等于</li>
          </ul>
          `
        },
        // {
        //   id: "25",
        //   name: "!=",
        //   type: 'symbol',
        //   dataType: "date",
        //   dataTypeName: "运算符",
        //   desc: `
        //   <ul>
        //     <li class="info">运算符 不等于</li>
        //   </ul>
        //   `
        // },
        // {
        //   id: "11",
        //   name: "SUM",
        //   type:'func',
        //   dataType: "number",
        //   dataTypeName: "求和",
        //   desc: `
        //   <ul>
        //     <li class="info">合计公式 SUM(1,2)=3</li>
        //     <li class="example">
        //         <span class="func">SUM(<span class="param">参数1</span>,<span class="param">...</span>)</span>
        //     </li>
        //   </ul>
        //   `,
        // },
        {
          id: "12",
          name: "min",
          type:'func',
          dataType: "number",
          dataTypeName: "取最小",
          desc: `
          <ul>
            <li class="info">取最小 MIN(1,2)=1</li>
            <li class="example">
                <span class="func">MIN(<span class="param">参数1</span>,<span class="param">...</span>)</span>
            </li>
          </ul>
          `,
        },
        {
          id: "13",
          name: "max",
          type:'func',
          dataType: "number",
          dataTypeName: "取最大",
          desc: `
          <ul>
            <li class="info">取最大 MAX(1,2)=2</li>
            <li class="example">
            <span class="func">MAX(<span class="param">参数1</span>,<span class="param">...</span>)</span>
            </li>
          </ul>
          `,
        },
        {
          id: "14",
          name: "if-else",
          type: 'func-if',
          dataType: "number",
          dataTypeName: "逻辑判断",
          desc: `
          <ul>
            <li class="info">逻辑判断 如果（）否则（）</li>
            <li class="example">
            <span class="func">if(<span class="param">参数1</span>,<span class="param">...</span>){}else{}</span>
            </li>
          </ul>
          `,
        },
        {
          id: "15",
          name: "else-if",
          type: 'else-if',
          dataType: "number",
          dataTypeName: "逻辑判断",
          desc: `
          <ul>
            <li class="info">逻辑判断 如果（）否则如果（）否则（）</li>
            <li class="example">
            <span class="func">if(<span class="param">参数1</span>,<span class="param">...</span>){}else if(<span class="param">参数1</span>,<span class="param">...</span>){}else{}</span>
            </li>
          </ul>
          `,
        },
        // {
        //   id: "16",
        //   name: "left_join",
        //   type:'func',
        //   dataType: "number",
        //   dataTypeName: "关联匹配",
        //   desc: `
        //   <ul>
        //     <li class="info">关联匹配 left_join(A=B,C=D;E>0)</li>
        //     <li class="example">
        //     <span class="func">left_join(<span class="param">参数1</span>=<span class="param">参数2</span>,<span class="param">参数3</span>=<span class="param">参数4</span>;<span class="param">参数4</span>>0,<span class="param">...</span>)</span>
        //     </li>
        //   </ul>
        //   `,
        // },
        // {
        //   id: "17",
        //   name: "is_not_empty",
        //   type:'func',
        //   dataType: "number",
        //   dataTypeName: "非空判断",
        //   desc: `
        //   <ul>
        //     <li class="info">非空判断 is_not_empty(1,2)</li>
        //     <li class="example">
        //     <span class="func">is_not_empty(<span class="param">参数1</span>,<span class="param">...</span>)</span>
        //     </li>
        //   </ul>
        //   `,
        // },
        // {
        //   id: "18",
        //   name: "include",
        //   type:'func',
        //   dataType: "number",
        //   dataTypeName: "是否存在",
        //   desc: `
        //   <ul>
        //     <li class="info">是否存在 include(1,2)</li>
        //     <li class="example">
        //     <span class="func">include(<span class="param">参数1</span>,<span class="param">...</span>)</span>
        //     </li>
        //   </ul>
        //   `,
        // },
        // {
        //   id: "19",
        //   name: "seq.set",
        //   type:'func',
        //   dataType: "number",
        //   dataTypeName: "集合",
        //   desc: `
        //   <ul>
        //     <li class="info">集合 seq.set(1,2)</li>
        //     <li class="example">
        //     <span class="func">seq.set(<span class="param">参数1</span>,<span class="param">...</span>)</span>
        //     </li>
        //   </ul>
        //   `,
        // },
      ],
    },
  ],
};
